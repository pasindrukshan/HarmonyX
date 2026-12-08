package com.harmonyx.user;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AccountUpdateForm {

    @NotBlank
    private String fullName;

    @NotBlank
    @Email
    private String email;
}
