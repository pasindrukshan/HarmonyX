package com.harmonyx.advertiser;

import com.harmonyx.catalog.Tag;
import com.harmonyx.catalog.TagRepository;
import com.harmonyx.catalog.TagType;
import com.harmonyx.security.CustomUserDetails;
import com.harmonyx.user.UserRepository;
import java.math.BigDecimal;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/** PBI-17/18/19/20 Advertiser Engagement, Campaigns, Targeting, Reports (Rukshan's part). */
@Controller
@RequiredArgsConstructor
public class AdvertiserController {

    private final AdCampaignRepository campaignRepository;
    private final TagRepository tagRepository;
    private final UserRepository userRepository;

    @GetMapping("/advertiser/dashboard")
    public String dashboard(@AuthenticationPrincipal CustomUserDetails principal, Model model) {
        model.addAttribute("campaigns", campaignRepository.findByAdvertiser(principal.getUser()));
        model.addAttribute("totalListeners", userRepository.countByRole(com.harmonyx.common.Role.LISTENER));
        model.addAttribute("genres", tagRepository.findByType(TagType.GENRE));
        return "advertiser/dashboard";
    }

    @PostMapping("/advertiser/campaigns")
    public String submitCampaign(@AuthenticationPrincipal CustomUserDetails principal,
                                  @RequestParam String name, @RequestParam BigDecimal budget,
                                  @RequestParam(required = false) Long targetGenreId) {
        Tag genre = targetGenreId == null ? null : tagRepository.findById(targetGenreId).orElse(null);
        AdCampaign campaign = AdCampaign.builder()
                .advertiser(principal.getUser())
                .name(name)
                .budget(budget)
                .targetGenre(genre)
                .status(CampaignStatus.PENDING)
                .build();
        campaignRepository.save(campaign);
        return "redirect:/advertiser/dashboard";
    }
}
