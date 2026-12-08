package com.harmonyx.user;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

/**
 * Backs UC-01 step 4 ("the visitor enters the required personal details,
 * email address, and password") plus step 5 (terms acceptance). The
 * artist-opt-in fields extend UC-01 to also cover the start of PBI-05
 * (Artist Profile & Verification Request) at the same step, instead of
 * requiring a separate signup later - checking "register as an artist"
 * reveals and requires stageName/portfolioLink/contactNumber.
 */
@Getter
@Setter
public class RegistrationForm {

    @NotBlank(message = "Please enter your full name")
    private String fullName;

    @NotBlank(message = "Please enter your email")
    @Email(message = "That doesn't look like a valid email")
    private String email;

    @NotBlank(message = "Please choose a password")
    @Size(min = 8, message = "Password must be at least 8 characters")
    private String password;

    private boolean acceptTerms;

    /** Opt-in checkbox; when true, the four fields below are required. */
    private boolean wantsArtist;

    private String stageName;
    private String portfolioLink;
    private String contactNumber;
}
