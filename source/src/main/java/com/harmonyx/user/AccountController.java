package com.harmonyx.user;

import com.harmonyx.security.CustomUserDetails;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

/**
 * PBI-09 self-service account management: a logged-in user viewing/editing
 * their own profile, changing password, or deleting their account.
 */
@Controller
@RequiredArgsConstructor
public class AccountController {

    private final AccountService accountService;

    @GetMapping("/account/dashboard")
    public String dashboard(@AuthenticationPrincipal CustomUserDetails principal, Model model) {
        model.addAttribute("user", principal.getUser());
        return "account/dashboard";
    }

    @GetMapping("/account/profile")
    public String profileForm(@AuthenticationPrincipal CustomUserDetails principal, Model model) {
        AccountUpdateForm form = new AccountUpdateForm();
        form.setFullName(principal.getUser().getFullName());
        form.setEmail(principal.getUser().getEmail());
        model.addAttribute("accountUpdateForm", form);
        return "account/profile";
    }

    @PostMapping("/account/profile")
    public String updateProfile(@AuthenticationPrincipal CustomUserDetails principal,
                                 @Valid @ModelAttribute("accountUpdateForm") AccountUpdateForm form,
                                 BindingResult binding, Model model) {
        if (binding.hasErrors()) {
            return "account/profile";
        }
        try {
            accountService.updateProfile(principal.getId(), form);
        } catch (AccountException ex) {
            model.addAttribute("formError", ex.getMessage());
            return "account/profile";
        }
        model.addAttribute("saved", true);
        return "account/profile";
    }

    @GetMapping("/account/password")
    public String passwordForm(Model model) {
        model.addAttribute("changePasswordForm", new ChangePasswordForm());
        return "account/password";
    }

    @PostMapping("/account/password")
    public String changePassword(@AuthenticationPrincipal CustomUserDetails principal,
                                  @Valid @ModelAttribute("changePasswordForm") ChangePasswordForm form,
                                  BindingResult binding, Model model) {
        if (binding.hasErrors()) {
            return "account/password";
        }
        try {
            accountService.changePassword(principal.getId(), form);
        } catch (AccountException ex) {
            model.addAttribute("formError", ex.getMessage());
            return "account/password";
        }
        model.addAttribute("saved", true);
        return "account/password";
    }

    @PostMapping("/account/delete")
    public String deleteAccount(@AuthenticationPrincipal CustomUserDetails principal, HttpServletRequest request) {
        accountService.deleteOwnAccount(principal.getId());
        SecurityContextHolder.clearContext();
        request.getSession().invalidate();
        return "redirect:/?accountDeleted=1";
    }
}
