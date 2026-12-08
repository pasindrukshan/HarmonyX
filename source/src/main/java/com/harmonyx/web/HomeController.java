package com.harmonyx.web;

import com.harmonyx.catalog.ArtistProfileRepository;
import com.harmonyx.catalog.SongRepository;
import com.harmonyx.catalog.SongStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * PBI-21 Guest Browsing (trending songs, public/no-auth) and the landing
 * page for PBI-24: when SecurityConfig's premiumAwareEntryPoint redirects a
 * guest here with ?premiumRequired=1, the template opens a Bootstrap modal
 * prompting registration instead of silently bouncing to /login.
 */
@Controller
@RequiredArgsConstructor
public class HomeController {

    private final SongRepository songRepository;
    private final ArtistProfileRepository artistProfileRepository;

    @GetMapping("/")
    public String home(@RequestParam(required = false) String premiumRequired,
                        @RequestParam(required = false) String next,
                        @RequestParam(required = false) String accountDeleted,
                        Model model) {
        model.addAttribute("trending", songRepository.findTop10ByStatusOrderByPlayCountDesc(SongStatus.APPROVED));
        model.addAttribute("totalArtists", artistProfileRepository.count());
        model.addAttribute("totalSongs", songRepository.countByStatus(SongStatus.APPROVED));
        model.addAttribute("premiumRequired", "1".equals(premiumRequired));
        model.addAttribute("next", next);
        model.addAttribute("accountDeleted", "1".equals(accountDeleted));
        return "home";
    }

    @GetMapping("/login")
    public String login() {
        return "auth/login";
    }
}
