package com.harmonyx.notification;

import com.harmonyx.security.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @GetMapping("/notifications")
    public String all(@AuthenticationPrincipal CustomUserDetails principal, Model model) {
        model.addAttribute("notifications", notificationService.recentFor(principal.getUser()));
        return "notification/list";
    }

    @PostMapping("/notifications/mark-read")
    public String markRead(@AuthenticationPrincipal CustomUserDetails principal) {
        notificationService.markAllRead(principal.getUser());
        return "redirect:/notifications";
    }
}
