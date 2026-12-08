package com.harmonyx.admin;

import com.harmonyx.advertiser.AdCampaignRepository;
import com.harmonyx.advertiser.CampaignStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

/** Admin-side review for PBI-18 Ad Campaign Submission (Rukshan's part). */
@Controller
@RequiredArgsConstructor
public class AdminCampaignController {

    private final AdCampaignRepository campaignRepository;

    @GetMapping("/admin/campaigns")
    public String list(Model model) {
        model.addAttribute("campaigns", campaignRepository.findAll());
        return "admin/campaigns";
    }

    @PostMapping("/admin/campaigns/{id}/approve")
    public String approve(@PathVariable Long id) {
        campaignRepository.findById(id).ifPresent(c -> {
            c.setStatus(CampaignStatus.APPROVED);
            campaignRepository.save(c);
        });
        return "redirect:/admin/campaigns";
    }

    @PostMapping("/admin/campaigns/{id}/reject")
    public String reject(@PathVariable Long id) {
        campaignRepository.findById(id).ifPresent(c -> {
            c.setStatus(CampaignStatus.REJECTED);
            campaignRepository.save(c);
        });
        return "redirect:/admin/campaigns";
    }
}
