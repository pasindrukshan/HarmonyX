package com.harmonyx.user;

import com.harmonyx.catalog.ArtistProfile;
import com.harmonyx.catalog.ArtistProfileRepository;
import com.harmonyx.catalog.VerificationStatus;
import com.harmonyx.common.AccountStatus;
import com.harmonyx.common.Role;
import com.harmonyx.mail.EmailService;
import com.harmonyx.notification.NotificationService;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implements UC-01 (Register Listener Account) end to end, plus the PBI-09
 * account-management operations a listener/artist can do to their own
 * profile. Sprint 1 tasks T-01.2/T-01.3 and T-09.2/T-09.3 live here.
 */
@Service
@RequiredArgsConstructor
public class AccountService {

    private static final int VERIFICATION_TOKEN_MINUTES = 30;
    private static final int RESET_TOKEN_MINUTES = 20;

    private final UserRepository userRepository;
    private final VerificationTokenRepository tokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;
    private final NotificationService notificationService;
    private final ArtistProfileRepository artistProfileRepository;

    @Value("${app.base-url}")
    private String baseUrl;

    /**
     * UC-01 main success flow, steps 6-9. When the visitor also ticked
     * "register as an artist", this additionally opens a PBI-05 artist
     * verification request (status PENDING) against the same account - the
     * person stays a LISTENER, with full listener access, until an admin
     * approves it via /admin/artist-verifications (see
     * ArtistVerificationController.approve(), which is what flips the role
     * to ARTIST). Asking for it once, at signup, avoids a separate "become
     * an artist" form later for the common case of someone who already
     * knows they want to publish.
     */
    @Transactional
    public User register(RegistrationForm form) {
        if (userRepository.existsByEmailIgnoreCase(form.getEmail())) {
            // A1 - Email already registered
            throw new AccountException("An account already exists for this email. Try logging in instead.");
        }
        if (form.isWantsArtist() && (isBlank(form.getStageName()) || isBlank(form.getPortfolioLink())
                || isBlank(form.getContactNumber()))) {
            throw new AccountException("Stage name, portfolio link, and contact number are required "
                    + "to request an artist account.");
        }

        User user = User.builder()
                .fullName(form.getFullName().trim())
                .email(form.getEmail().trim().toLowerCase())
                .password(passwordEncoder.encode(form.getPassword()))
                .role(Role.LISTENER)
                .status(AccountStatus.PENDING_VERIFICATION)
                .build();
        userRepository.save(user);

        if (form.isWantsArtist()) {
            artistProfileRepository.save(ArtistProfile.builder()
                    .user(user)
                    .stageName(form.getStageName().trim())
                    .portfolioLink(form.getPortfolioLink().trim())
                    .contactNumber(form.getContactNumber().trim())
                    .verificationStatus(VerificationStatus.PENDING)
                    .build());
        }

        issueVerificationToken(user);
        return user;
    }

    private static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }

    private void issueVerificationToken(User user) {
        tokenRepository.deleteByUserAndType(user, TokenType.REGISTRATION);
        String rawToken = UUID.randomUUID().toString();
        VerificationToken token = VerificationToken.builder()
                .token(rawToken)
                .user(user)
                .type(TokenType.REGISTRATION)
                .expiresAt(LocalDateTime.now().plusMinutes(VERIFICATION_TOKEN_MINUTES))
                .build();
        tokenRepository.save(token);
        String link = baseUrl + "/verify?token=" + rawToken;
        emailService.sendVerificationEmail(user.getEmail(), user.getFullName(), link);
    }

    /** UC-01 main success flow, steps 10-12, plus A3 (expired link). */
    @Transactional
    public boolean verify(String rawToken) {
        VerificationToken token = tokenRepository.findByToken(rawToken)
                .orElseThrow(() -> new AccountException("This verification link is invalid."));

        if (token.getType() != TokenType.REGISTRATION) {
            throw new AccountException("This verification link is invalid.");
        }
        if (token.isExpired()) {
            return false; // A3 - caller offers "resend verification email"
        }

        User user = token.getUser();
        user.setStatus(AccountStatus.ACTIVE);
        userRepository.save(user);
        tokenRepository.delete(token);
        return true;
    }

    /** A3 alternative flow: request a fresh verification link. */
    @Transactional
    public void resendVerification(String email) {
        userRepository.findByEmailIgnoreCase(email)
                .filter(u -> u.getStatus() == AccountStatus.PENDING_VERIFICATION)
                .ifPresent(this::issueVerificationToken);
        // Deliberately silent if no match, so this endpoint can't be used to
        // probe which emails are registered.
    }

    @Transactional
    public void requestPasswordReset(String email) {
        userRepository.findByEmailIgnoreCase(email).ifPresent(user -> {
            tokenRepository.deleteByUserAndType(user, TokenType.PASSWORD_RESET);
            String rawToken = UUID.randomUUID().toString();
            VerificationToken token = VerificationToken.builder()
                    .token(rawToken)
                    .user(user)
                    .type(TokenType.PASSWORD_RESET)
                    .expiresAt(LocalDateTime.now().plusMinutes(RESET_TOKEN_MINUTES))
                    .build();
            tokenRepository.save(token);
            String link = baseUrl + "/reset-password?token=" + rawToken;
            emailService.sendPasswordResetEmail(user.getEmail(), user.getFullName(), link);
        });
    }

    @Transactional
    public void resetPassword(String rawToken, String newPassword) {
        VerificationToken token = tokenRepository.findByToken(rawToken)
                .filter(t -> t.getType() == TokenType.PASSWORD_RESET)
                .orElseThrow(() -> new AccountException("This reset link is invalid or has expired."));
        if (token.isExpired()) {
            tokenRepository.delete(token);
            throw new AccountException("This reset link has expired. Please request a new one.");
        }
        User user = token.getUser();
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
        tokenRepository.delete(token);
    }

    // ---- PBI-09 User Account Management ----

    @Transactional
    public void updateProfile(Long userId, AccountUpdateForm form) {
        User user = getOrThrow(userId);
        String newEmail = form.getEmail().trim().toLowerCase();
        if (!newEmail.equalsIgnoreCase(user.getEmail()) && userRepository.existsByEmailIgnoreCase(newEmail)) {
            throw new AccountException("That email is already in use by another account.");
        }
        user.setFullName(form.getFullName().trim());
        user.setEmail(newEmail);
        userRepository.save(user);
    }

    @Transactional
    public void changePassword(Long userId, ChangePasswordForm form) {
        User user = getOrThrow(userId);
        if (!passwordEncoder.matches(form.getCurrentPassword(), user.getPassword())) {
            throw new AccountException("Current password is incorrect.");
        }
        user.setPassword(passwordEncoder.encode(form.getNewPassword()));
        userRepository.save(user);
    }

    @Transactional
    public void deleteOwnAccount(Long userId) {
        userRepository.deleteById(userId);
    }

    public User getOrThrow(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new AccountException("Account not found."));
    }

    // ---- Admin-facing account management (still PBI-09; role assignment /
    // suspend-reactivate borrows from Rukshan's UC-06 for the account list UI) ----

    public List<User> findAll() {
        return userRepository.findAll();
    }

    @Transactional
    public void setRole(Long userId, Role role) {
        User user = getOrThrow(userId);
        user.setRole(role);
        userRepository.save(user);
    }

    @Transactional
    public void suspend(Long userId, String reason) {
        User user = getOrThrow(userId);
        user.setStatus(AccountStatus.SUSPENDED);
        user.setSuspensionReason(reason);
        userRepository.save(user);
        emailService.sendNotification(user.getEmail(), "Your HarmonyX account has been suspended",
                "Reason: " + reason);
        notificationService.notify(user, "Your account has been suspended. Reason: " + reason, null);
    }

    @Transactional
    public void reactivate(Long userId) {
        User user = getOrThrow(userId);
        user.setStatus(AccountStatus.ACTIVE);
        user.setSuspensionReason(null);
        userRepository.save(user);
        emailService.sendNotification(user.getEmail(), "Your HarmonyX account has been reactivated",
                "You can log in again.");
        notificationService.notify(user, "Your account has been reactivated.", null);
    }

    @Transactional
    public void adminDelete(Long userId) {
        userRepository.deleteById(userId);
    }
}
