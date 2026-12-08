package com.harmonyx.admin;

import com.harmonyx.catalog.ArtistProfile;
import com.harmonyx.catalog.ArtistProfileRepository;
import com.harmonyx.catalog.VerificationStatus;
import com.harmonyx.common.Role;
import com.harmonyx.mail.EmailService;
import com.harmonyx.notification.NotificationService;
import com.harmonyx.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/** PBI-10 Artist Verification (Admin) - Rameen's part. */
@Controller
@RequiredArgsConstructor
public class ArtistVerificationController {

    private final ArtistProfileRepository artistProfileRepository;
    private final UserRepository userRepository;
    private final EmailService emailService;
    private final NotificationService notificationService;

    @GetMapping("/admin/artist-verifications")
    public String pending(Model model) {
        model.addAttribute("profiles", artistProfileRepository.findByVerificationStatus(VerificationStatus.PENDING));
        return "admin/artist-verifications";
    }

    @PostMapping("/admin/artist-verifications/{id}/approve")
    @Transactional
    public String approve(@PathVariable Long id) {
        ArtistProfile profile = decide(id, VerificationStatus.VERIFIED, "Your artist account has been verified",
                "You can now upload music to HarmonyX.");
        // This is the moment a listener who opted in at registration actually
        // becomes an ARTIST - approval both verifies the profile and grants
        // the role that unlocks /artist/** (see SecurityConfig).
        profile.getUser().setRole(Role.ARTIST);
        userRepository.save(profile.getUser());
        return "redirect:/admin/artist-verifications";
    }

    @PostMapping("/admin/artist-verifications/{id}/reject")
    @Transactional
    public String reject(@PathVariable Long id, @RequestParam String reason) {
        decide(id, VerificationStatus.REJECTED, "Your artist verification was declined", reason);
        return "redirect:/admin/artist-verifications";
    }

    private ArtistProfile decide(Long id, VerificationStatus status, String subject, String body) {
        ArtistProfile profile = artistProfileRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Artist profile not found"));
        profile.setVerificationStatus(status);
        artistProfileRepository.save(profile);
        emailService.sendNotification(profile.getUser().getEmail(), subject, body);
        notificationService.notify(profile.getUser(), subject + " — " + body, "/artist/profile");
        return profile;
    }
}
