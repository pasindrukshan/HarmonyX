package com.harmonyx.admin;

import com.harmonyx.common.Role;
import com.harmonyx.user.AccountService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Admin console for PBI-09 (User Account Management). The suspend/reactivate
 * actions here are the lightweight counterpart to Rukshan's fuller UC-06
 * workflow (durations, audit log) - this screen only needs an on/off switch
 * plus a reason so the rest of account management has somewhere to live.
 */
@Controller
@RequiredArgsConstructor
public class AdminUserController {

    private final AccountService accountService;

    @GetMapping("/admin/users")
    public String list(Model model) {
        model.addAttribute("users", accountService.findAll());
        model.addAttribute("roles", Role.values());
        return "admin/users";
    }

    @PostMapping("/admin/users/{id}/role")
    public String changeRole(@PathVariable Long id, @RequestParam Role role) {
        accountService.setRole(id, role);
        return "redirect:/admin/users";
    }

    @PostMapping("/admin/users/{id}/suspend")
    public String suspend(@PathVariable Long id, @RequestParam String reason) {
        accountService.suspend(id, reason);
        return "redirect:/admin/users";
    }

    @PostMapping("/admin/users/{id}/reactivate")
    public String reactivate(@PathVariable Long id) {
        accountService.reactivate(id);
        return "redirect:/admin/users";
    }

    @PostMapping("/admin/users/{id}/delete")
    public String delete(@PathVariable Long id) {
        accountService.adminDelete(id);
        return "redirect:/admin/users";
    }
}
