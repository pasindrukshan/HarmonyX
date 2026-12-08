package com.harmonyx.recommendation;

import com.harmonyx.catalog.ArtistProfileRepository;
import com.harmonyx.catalog.CatalogException;
import com.harmonyx.catalog.SongRepository;
import com.harmonyx.security.CustomUserDetails;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

/** UC-04 + PBI-07 (Premathilaka's part). Login-gated per PBI-24. */
@Controller
@RequiredArgsConstructor
public class RecommendationController {

    private final RecommendationService recommendationService;
    private final SongRepository songRepository;
    private final ArtistProfileRepository artistProfileRepository;

    @GetMapping("/recommendations")
    public String recommendations(@AuthenticationPrincipal CustomUserDetails principal, Model model) {
        List<RecommendedSong> picks = recommendationService.personalizedRecommendations(principal.getUser());
        model.addAttribute("picks", picks);
        model.addAttribute("aiPowered", !picks.isEmpty() && picks.get(0).reason() != null);
        return "recommendation/list";
    }

    @PostMapping("/recommendations/play/{songId}")
    public String play(@PathVariable Long songId, @AuthenticationPrincipal CustomUserDetails principal) {
        var song = songRepository.findById(songId).orElseThrow(() -> new CatalogException("Song not found"));
        recommendationService.recordPlay(principal.getUser(), song);
        return "redirect:/songs/" + songId;
    }

    @GetMapping("/artist/analytics")
    public String artistAnalytics(@AuthenticationPrincipal CustomUserDetails principal, Model model) {
        var artist = artistProfileRepository.findByUser(principal.getUser())
                .orElseThrow(() -> new CatalogException("Create your artist profile first."));
        model.addAttribute("analytics", recommendationService.analyticsFor(artist));
        return "artist/analytics";
    }
}
