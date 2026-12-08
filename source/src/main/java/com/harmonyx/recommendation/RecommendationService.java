package com.harmonyx.recommendation;

import com.harmonyx.catalog.ArtistProfile;
import com.harmonyx.catalog.Song;
import com.harmonyx.catalog.SongRepository;
import com.harmonyx.catalog.SongStatus;
import com.harmonyx.catalog.Tag;
import com.harmonyx.user.User;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * UC-04 Receive Personalized Music Recommendations (Premathilaka's part).
 * A1 (new listener with no history) falls back to trending; steps 3-7 of the
 * main flow are approximated here as "match tags of recently played songs".
 * An optional AI-powered path (harmonyx.recommendations.mode=ai) swaps the
 * heuristic for a Claude-ranked list with per-track reasoning - see
 * {@link #personalizedRecommendations}.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class RecommendationService {

    private final PlayHistoryRepository playHistoryRepository;
    private final SongRepository songRepository;
    private final AiRecommendationService aiRecommendationService;

    @Value("${harmonyx.recommendations.mode:heuristic}")
    private String recommendationsMode;

    @Transactional
    public void recordPlay(User listener, Song song) {
        playHistoryRepository.save(PlayHistory.builder().listener(listener).song(song).build());
        song.setPlayCount(song.getPlayCount() + 1);
        songRepository.save(song);
    }

    public List<Song> recommendationsFor(User listener) {
        List<PlayHistory> history = playHistoryRepository.findTop20ByListenerOrderByPlayedAtDesc(listener);
        List<Song> approved = songRepository.findByStatus(SongStatus.APPROVED);

        if (history.isEmpty()) {
            // A1 - New listener: trending + newly released.
            return approved.stream()
                    .sorted(Comparator.comparing(Song::getPlayCount).reversed())
                    .limit(10)
                    .toList();
        }

        Set<Tag> likedTags = history.stream()
                .flatMap(h -> h.getSong().getTags().stream())
                .collect(Collectors.toSet());
        Set<Long> alreadyPlayed = history.stream().map(h -> h.getSong().getId()).collect(Collectors.toSet());

        return approved.stream()
                .filter(s -> !alreadyPlayed.contains(s.getId()))
                .sorted(Comparator.<Song>comparingLong(
                        s -> s.getTags().stream().filter(likedTags::contains).count()).reversed()
                        .thenComparing(Comparator.comparing(Song::getPlayCount).reversed()))
                .limit(10)
                .toList();
    }

    /**
     * What the /recommendations page actually calls. Tries the AI engine
     * first when enabled and configured; any failure (missing key, network,
     * bad reply) is logged and swallowed, falling back to the heuristic so a
     * misconfigured or rate-limited AI path never breaks the page.
     */
    public List<RecommendedSong> personalizedRecommendations(User listener) {
        if ("ai".equalsIgnoreCase(recommendationsMode) && aiRecommendationService.isConfigured()) {
            try {
                List<PlayHistory> history = playHistoryRepository.findTop20ByListenerOrderByPlayedAtDesc(listener);
                List<RecommendedSong> aiPicks = aiRecommendationService.recommend(listener, history);
                if (!aiPicks.isEmpty()) {
                    return aiPicks;
                }
            } catch (Exception e) {
                log.warn("AI recommendations failed for listener {}, falling back to heuristic: {}",
                        listener.getId(), e.getMessage());
            }
        }
        return recommendationsFor(listener).stream().map(RecommendedSong::heuristic).toList();
    }

    // ---- PBI-07 Artist Analytics Dashboard ----

    public record ArtistAnalytics(long totalSongs, long totalPlays, Song topSong) {}

    public ArtistAnalytics analyticsFor(ArtistProfile artist) {
        List<Song> songs = songRepository.findByArtist(artist);
        long totalPlays = songs.stream().mapToLong(Song::getPlayCount).sum();
        Song top = songs.stream().max(Comparator.comparing(Song::getPlayCount)).orElse(null);
        return new ArtistAnalytics(songs.size(), totalPlays, top);
    }
}
