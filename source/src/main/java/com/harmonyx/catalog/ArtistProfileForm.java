package com.harmonyx.catalog;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ArtistProfileForm {
    @NotBlank
    private String stageName;
    private String bio;
}
