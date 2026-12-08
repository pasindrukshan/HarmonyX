package com.harmonyx.config;

import com.harmonyx.security.CustomUserDetailsService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Central access-control map for every persona. This is Dissanayake's
 * PBI-09 "role-based access control" task made concrete: each URL prefix
 * below corresponds to one persona's controllers.
 */
@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final CustomUserDetailsService userDetailsService;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    /**
     * PBI-24 (Registration Prompt for Premium Features): instead of the
     * default "redirect straight to /login", a guest who hits a listener-only
     * page is sent home with a flag that opens the registration-prompt modal.
     */
    @Bean
    public AuthenticationEntryPoint premiumAwareEntryPoint() {
        return (HttpServletRequest request, HttpServletResponse response, AuthenticationException authException)
                -> {
            String uri = request.getRequestURI();
            if (uri.startsWith("/playlists") || uri.startsWith("/recommendations")) {
                response.sendRedirect(request.getContextPath() + "/?premiumRequired=1&next=" + uri);
            } else {
                response.sendRedirect(request.getContextPath() + "/login");
            }
        };
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            // The default XorCsrfTokenRequestAttributeHandler (BREACH-protected
            // tokens) doesn't match what Thymeleaf's th:action auto-injects into
            // forms via RequestDataValueProcessor, which embeds the raw token.
            // The plain handler keeps every server-rendered form working.
            .csrf(csrf -> csrf.csrfTokenRequestHandler(new CsrfTokenRequestAttributeHandler()))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/css/**", "/js/**", "/images/**", "/webjars/**", "/docs/**", "/audio/**").permitAll()
                // more specific than the /songs/** permitAll below, so it must come first
                .requestMatchers("/songs/*/reviews/**").hasAnyRole("LISTENER", "ADMIN")
                .requestMatchers("/", "/browse/**", "/songs/**", "/artists/public/**").permitAll()
                .requestMatchers("/register", "/verify", "/resend-verification",
                        "/forgot-password", "/reset-password", "/login").permitAll()
                .requestMatchers("/admin/**").hasRole("ADMIN")
                .requestMatchers("/moderation/**").hasAnyRole("ADMIN", "MODERATOR")
                .requestMatchers("/reviews/**").hasAnyRole("REVIEW_MANAGER", "ADMIN")
                .requestMatchers("/artist/**").hasAnyRole("ARTIST", "ADMIN")
                .requestMatchers("/advertiser/**").hasAnyRole("ADVERTISER", "ADMIN")
                .requestMatchers("/playlists/**", "/recommendations/**").hasAnyRole("LISTENER", "ADMIN")
                .requestMatchers("/account/**").authenticated()
                .anyRequest().authenticated())
            .formLogin(form -> form
                .loginPage("/login")
                .loginProcessingUrl("/login")
                .defaultSuccessUrl("/account/dashboard", false)
                .failureUrl("/login?error")
                .permitAll())
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/")
                .permitAll())
            .exceptionHandling(ex -> ex.authenticationEntryPoint(premiumAwareEntryPoint()))
            .authenticationProvider(authenticationProvider());
        return http.build();
    }
}
