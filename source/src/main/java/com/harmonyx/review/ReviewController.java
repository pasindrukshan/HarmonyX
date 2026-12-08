package com.harmonyx.review;

import com.harmonyx.catalog.CatalogException;
import com.harmonyx.catalog.SongRepository;
import com.harmonyx.security.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Listener-facing CRUD for PBI-04 song reviews: create, update (own review
 * only, reverts to PENDING), delete (own review only). Reading reviews
 * happens inline on the song detail page - see CatalogController.
 */
@Controller
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;
    private final SongRepository songRepository;

    @PostMapping("/songs/{songId}/reviews")
    public String submit(@PathVariable Long songId, @RequestParam int rating,
                          @RequestParam(required = false) String comment,
                          @AuthenticationPrincipal CustomUserDetails principal,
                          RedirectAttributes redirectAttributes) {
        var song = songRepository.findById(songId).orElseThrow(() -> new CatalogException("Song not found"));
        try {
            reviewService.submit(song, principal.getUser(), rating, comment);
        } catch (ReviewException ex) {
            redirectAttributes.addFlashAttribute("reviewError", ex.getMessage());
        }
        return "redirect:/songs/" + songId;
    }

    @PostMapping("/songs/{songId}/reviews/{reviewId}/edit")
    public String edit(@PathVariable Long songId, @PathVariable Long reviewId,
                        @RequestParam int rating, @RequestParam(required = false) String comment,
                        @AuthenticationPrincipal CustomUserDetails principal,
                        RedirectAttributes redirectAttributes) {
        try {
            reviewService.update(reviewId, principal.getUser(), rating, comment);
        } catch (ReviewException ex) {
            redirectAttributes.addFlashAttribute("reviewError", ex.getMessage());
        }
        return "redirect:/songs/" + songId;
    }

    @PostMapping("/songs/{songId}/reviews/{reviewId}/delete")
    public String delete(@PathVariable Long songId, @PathVariable Long reviewId,
                          @AuthenticationPrincipal CustomUserDetails principal,
                          RedirectAttributes redirectAttributes) {
        try {
            reviewService.deleteOwn(reviewId, principal.getUser());
        } catch (ReviewException ex) {
            redirectAttributes.addFlashAttribute("reviewError", ex.getMessage());
        }
        return "redirect:/songs/" + songId;
    }
}
