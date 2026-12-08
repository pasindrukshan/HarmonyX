package com.harmonyx.moderation;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/** UC-05 dashboard + comment moderation queue (Rameen's part). */
@Controller
@RequiredArgsConstructor
public class ContentReviewController {

    private final ContentReviewService contentReviewService;

    @GetMapping("/moderation/songs")
    public String pendingSongs(Model model) {
        model.addAttribute("songs", contentReviewService.pendingSongs());
        return "moderation/songs";
    }

    @PostMapping("/moderation/songs/{id}/approve")
    public String approve(@PathVariable Long id, @RequestParam(required = false) String note) {
        contentReviewService.approve(id, note);
        return "redirect:/moderation/songs";
    }

    @PostMapping("/moderation/songs/{id}/request-changes")
    public String requestChanges(@PathVariable Long id, @RequestParam String note) {
        contentReviewService.requestChanges(id, note);
        return "redirect:/moderation/songs";
    }

    @PostMapping("/moderation/songs/{id}/reject")
    public String reject(@PathVariable Long id, @RequestParam String reason) {
        contentReviewService.reject(id, reason);
        return "redirect:/moderation/songs";
    }

    @PostMapping("/moderation/songs/{id}/copyright-removal")
    public String removeForCopyright(@PathVariable Long id, @RequestParam String reason) {
        contentReviewService.removeForCopyright(id, reason);
        return "redirect:/moderation/songs";
    }

    @GetMapping("/moderation/comments")
    public String reportedComments(Model model) {
        model.addAttribute("comments", contentReviewService.reportedComments());
        return "moderation/comments";
    }

    @PostMapping("/moderation/comments/{id}/remove")
    public String removeComment(@PathVariable Long id) {
        contentReviewService.removeComment(id);
        return "redirect:/moderation/comments";
    }

    @PostMapping("/moderation/comments/{id}/approve")
    public String approveComment(@PathVariable Long id) {
        contentReviewService.approveComment(id);
        return "redirect:/moderation/comments";
    }
}
