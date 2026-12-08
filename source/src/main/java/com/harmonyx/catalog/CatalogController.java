package com.harmonyx.catalog;

import com.harmonyx.review.ReviewService;
import com.harmonyx.security.CustomUserDetails;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * PBI-02 Search & Discovery + PBI-21/22 Guest Browsing/Preview (Muneer's
 * part) and PBI-23 Public Artist Profile (Muhadh's part). All public.
 */
@Controller
@RequiredArgsConstructor
public class CatalogController {

    private final SongRepository songRepository;
    private final ArtistProfileRepository artistProfileRepository;
    private final TagRepository tagRepository;
    private final ReviewService reviewService;

    @GetMapping("/browse")
    public String browse(@RequestParam(required = false) String q,
                          @RequestParam(required = false) String genre,
                          @RequestParam(required = false) String mood,
                          Model model) {
        List<Song> songs = (q == null || q.isBlank())
                ? songRepository.findTop10ByStatusOrderByPlayCountDesc(SongStatus.APPROVED)
                : songRepository.findByStatusAndTitleContainingIgnoreCase(SongStatus.APPROVED, q.trim());

        if (genre != null && !genre.isBlank()) {
            songs = songs.stream()
                    .filter(s -> s.getTags().stream().anyMatch(t -> t.getName().equalsIgnoreCase(genre)))
                    .toList();
        }
        if (mood != null && !mood.isBlank()) {
            songs = songs.stream()
                    .filter(s -> s.getTags().stream().anyMatch(t -> t.getName().equalsIgnoreCase(mood)))
                    .toList();
        }

        model.addAttribute("songs", songs);
        model.addAttribute("query", q);
        model.addAttribute("selectedGenre", genre);
        model.addAttribute("selectedMood", mood);
        model.addAttribute("genres", tagRepository.findByType(TagType.GENRE));
        model.addAttribute("moods", tagRepository.findByType(TagType.MOOD));
        return "catalog/browse";
    }

    @GetMapping("/songs/{id}")
    public String songDetail(@PathVariable Long id,
                              @AuthenticationPrincipal CustomUserDetails principal,
                              Model model) {
        Song song = songRepository.findById(id)
                .orElseThrow(() -> new CatalogException("Song not found"));
        model.addAttribute("song", song);
        model.addAttribute("reviews", reviewService.approvedFor(song));
        model.addAttribute("myReview", principal == null ? null : reviewService.ownReview(song, principal.getUser()));
        return "catalog/song-detail";
    }

    @GetMapping("/artists/public/{id}")
    public String publicProfile(@PathVariable Long id, Model model) {
        ArtistProfile artist = artistProfileRepository.findById(id)
                .orElseThrow(() -> new CatalogException("Artist not found"));
        model.addAttribute("artist", artist);
        model.addAttribute("songs", songRepository.findByArtist(artist).stream()
                .filter(s -> s.getStatus() == SongStatus.APPROVED).toList());
        return "catalog/artist-public";
    }
}
