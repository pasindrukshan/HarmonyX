package com.harmonyx.report;

import com.harmonyx.advertiser.AdCampaignRepository;
import com.harmonyx.catalog.ArtistProfileRepository;
import com.harmonyx.catalog.Song;
import com.harmonyx.catalog.SongRepository;
import com.harmonyx.catalog.SongStatus;
import com.harmonyx.catalog.VerificationStatus;
import com.harmonyx.common.AccountStatus;
import com.harmonyx.common.Role;
import com.harmonyx.playlist.PlaylistRepository;
import com.harmonyx.user.User;
import com.harmonyx.user.UserRepository;
import java.time.LocalDateTime;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * PBI-11 System-wide Reports (T-11.1 report design / T-11.2 aggregation
 * API). This is computed on demand rather than stored, because with the
 * platform's current scale a handful of COUNT queries is cheaper than
 * maintaining a separate report-history table - see UC-11's postcondition,
 * which only requires the admin to see current platform state, not a
 * time series.
 */
@Service
@RequiredArgsConstructor
public class ReportService {

    private final UserRepository userRepository;
    private final SongRepository songRepository;
    private final ArtistProfileRepository artistProfileRepository;
    private final PlaylistRepository playlistRepository;
    private final AdCampaignRepository adCampaignRepository;

    public PlatformReport generate() {
        Map<Role, Long> usersByRole = new EnumMap<>(Role.class);
        for (Role role : Role.values()) {
            usersByRole.put(role, userRepository.countByRole(role));
        }

        List<User> allUsers = userRepository.findAll();
        long pending = allUsers.stream().filter(u -> u.getStatus() == AccountStatus.PENDING_VERIFICATION).count();
        long suspended = allUsers.stream().filter(u -> u.getStatus() == AccountStatus.SUSPENDED).count();

        long totalPlays = songRepository.findAll().stream().mapToLong(Song::getPlayCount).sum();

        return new PlatformReport(
                LocalDateTime.now(),
                allUsers.size(),
                usersByRole,
                pending,
                suspended,
                songRepository.count(),
                songRepository.countByStatus(SongStatus.PENDING_APPROVAL),
                songRepository.countByStatus(SongStatus.APPROVED),
                artistProfileRepository.count(),
                artistProfileRepository.findByVerificationStatus(VerificationStatus.VERIFIED).size(),
                playlistRepository.count(),
                adCampaignRepository.count(),
                totalPlays
        );
    }

    public String toCsv() {
        PlatformReport r = generate();
        StringBuilder csv = new StringBuilder("metric,value\n");
        csv.append("generated_at,").append(r.generatedAt()).append('\n');
        csv.append("total_users,").append(r.totalUsers()).append('\n');
        r.usersByRole().forEach((role, count) -> csv.append("users_").append(role.name().toLowerCase())
                .append(',').append(count).append('\n'));
        csv.append("pending_verification,").append(r.pendingVerification()).append('\n');
        csv.append("suspended_accounts,").append(r.suspendedAccounts()).append('\n');
        csv.append("total_songs,").append(r.totalSongs()).append('\n');
        csv.append("pending_approval_songs,").append(r.pendingApprovalSongs()).append('\n');
        csv.append("approved_songs,").append(r.approvedSongs()).append('\n');
        csv.append("total_artists,").append(r.totalArtists()).append('\n');
        csv.append("verified_artists,").append(r.verifiedArtists()).append('\n');
        csv.append("total_playlists,").append(r.totalPlaylists()).append('\n');
        csv.append("total_campaigns,").append(r.totalCampaigns()).append('\n');
        csv.append("total_plays,").append(r.totalPlaysAcrossCatalog()).append('\n');
        return csv.toString();
    }
}
