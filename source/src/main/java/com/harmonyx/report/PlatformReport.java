package com.harmonyx.report;

import com.harmonyx.common.Role;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * Snapshot returned by {@link ReportService#generate()} for UC-11 System-wide
 * Reports (T-11.1/T-11.2). A plain record (not persisted) since the report is
 * always computed fresh from current data - see the class javadoc on
 * ReportService for why that trade-off was made over storing history rows.
 */
public record PlatformReport(
        LocalDateTime generatedAt,
        long totalUsers,
        Map<Role, Long> usersByRole,
        long pendingVerification,
        long suspendedAccounts,
        long totalSongs,
        long pendingApprovalSongs,
        long approvedSongs,
        long totalArtists,
        long verifiedArtists,
        long totalPlaylists,
        long totalCampaigns,
        long totalPlaysAcrossCatalog
) {}
