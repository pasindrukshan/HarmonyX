package com.harmonyx.review;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * The REVIEW_MANAGER console: approve/reject the pending queue, remove any
 * review after the fact, and read aggregate insights for retros/meetings.
 */
@Controller
@RequiredArgsConstructor
public class ReviewManagerController {

    private final ReviewService reviewService;

    @GetMapping("/reviews/queue")
    public String queue(Model model) {
        model.addAttribute("reviews", reviewService.pendingQueue());
        return "review/queue";
    }

    @PostMapping("/reviews/{id}/approve")
    public String approve(@PathVariable Long id, @RequestParam(required = false) String note) {
        reviewService.approve(id, note);
        return "redirect:/reviews/queue";
    }

    @PostMapping("/reviews/{id}/reject")
    public String reject(@PathVariable Long id, @RequestParam(required = false) String note) {
        reviewService.reject(id, note);
        return "redirect:/reviews/queue";
    }

    @GetMapping("/reviews/all")
    public String all(Model model) {
        model.addAttribute("reviews", reviewService.all());
        return "review/all";
    }

    @PostMapping("/reviews/{id}/remove")
    public String remove(@PathVariable Long id) {
        reviewService.removeByManager(id);
        return "redirect:/reviews/all";
    }

    @GetMapping("/reviews/insights")
    public String insights(Model model) {
        model.addAttribute("insights", reviewService.insights());
        return "review/insights";
    }
}
