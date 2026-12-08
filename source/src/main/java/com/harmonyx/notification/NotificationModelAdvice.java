package com.harmonyx.notification;

import com.harmonyx.security.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/**
 * Makes the bell icon's unread count and recent list available on every
 * sidebar page without every controller having to fetch them - the
 * Thymeleaf fragment just reads ${unreadNotifications}/${recentNotifications}.
 */
@ControllerAdvice
@RequiredArgsConstructor
public class NotificationModelAdvice {

    private final NotificationService notificationService;

    @ModelAttribute
    public void addNotifications(@AuthenticationPrincipal CustomUserDetails principal, Model model) {
        if (principal == null) {
            return;
        }
        model.addAttribute("unreadNotifications", notificationService.unreadCount(principal.getUser()));
        model.addAttribute("recentNotifications", notificationService.recentFor(principal.getUser()));
    }
}
