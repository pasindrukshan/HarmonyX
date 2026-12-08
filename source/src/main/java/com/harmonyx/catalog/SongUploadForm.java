package com.harmonyx.catalog;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;
import org.springframework.web.multipart.MultipartFile;

@Getter
@Setter
public class SongUploadForm {
    @NotBlank
    private String title;
    private String language;
    private String lyrics;
    private MultipartFile audioFile;
    private MultipartFile coverImage;
    private Long albumId;
    /** Comma-separated tag names, e.g. "Pop, Happy". */
    private String tagNames;
}
