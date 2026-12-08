package com.harmonyx.user;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Public-facing side of UC-01 (Register Listener Account): the pages a
 * Visitor walks through before they have a session at all.
 */
@Controller
@RequiredArgsConstructor
public class RegistrationController {

    private final AccountService accountService;

    @GetMapping("/register")
    public String showForm(Model model) {
        model.addAttribute("registrationForm", new RegistrationForm());
        return "auth/register";
    }

    @PostMapping("/register")
    public String submit(@Valid @ModelAttribute("registrationForm") RegistrationForm form,
                          BindingResult binding, Model model) {
        if (!form.isAcceptTerms()) {
            binding.reject("terms", "You must accept the platform terms to continue.");
        }
        if (binding.hasErrors()) {
            return "auth/register";
        }
        try {
            accountService.register(form);
        } catch (AccountException ex) {
            model.addAttribute("formError", ex.getMessage());
            return "auth/register";
        }
        model.addAttribute("email", form.getEmail());
        model.addAttribute("wantsArtist", form.isWantsArtist());
        return "auth/register-success";
    }

    @GetMapping("/verify")
    public String verify(@RequestParam String token, Model model) {
        boolean verified;
        try {
            verified = accountService.verify(token);
        } catch (AccountException ex) {
            model.addAttribute("error", ex.getMessage());
            return "auth/verify-result";
        }
        if (verified) {
            model.addAttribute("success", true);
        } else {
            model.addAttribute("expired", true);
        }
        return "auth/verify-result";
    }

    @PostMapping("/resend-verification")
    public String resend(@RequestParam String email, Model model) {
        accountService.resendVerification(email);
        model.addAttribute("email", email);
        return "auth/resend-sent";
    }

    @GetMapping("/forgot-password")
    public String forgotPasswordForm() {
        return "auth/forgot-password";
    }

    @PostMapping("/forgot-password")
    public String forgotPasswordSubmit(@RequestParam String email, Model model) {
        accountService.requestPasswordReset(email);
        model.addAttribute("email", email);
        return "auth/forgot-password-sent";
    }

    @GetMapping("/reset-password")
    public String resetPasswordForm(@RequestParam String token, Model model) {
        model.addAttribute("token", token);
        return "auth/reset-password";
    }

    @PostMapping("/reset-password")
    public String resetPasswordSubmit(@RequestParam String token, @RequestParam String password, Model model) {
        try {
            accountService.resetPassword(token, password);
        } catch (AccountException ex) {
            model.addAttribute("token", token);
            model.addAttribute("formError", ex.getMessage());
            return "auth/reset-password";
        }
        return "auth/reset-password-success";
    }
}
