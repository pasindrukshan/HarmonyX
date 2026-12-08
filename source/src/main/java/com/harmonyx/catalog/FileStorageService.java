package com.harmonyx.catalog;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

/**
 * Local-disk storage for uploaded audio/artwork (UC-02 step 3, T-06.3).
 * Files land under app.upload-dir and are served back at /uploads/** via the
 * resource handler registered in WebMvcConfig.
 */
@Service
public class FileStorageService {

    @Value("${app.upload-dir}")
    private String uploadDir;

    public String store(MultipartFile file, String subfolder) {
        if (file == null || file.isEmpty()) {
            return null;
        }
        try {
            Path targetDir = Path.of(uploadDir, subfolder);
            Files.createDirectories(targetDir);
            String original = file.getOriginalFilename() == null ? "file" : file.getOriginalFilename();
            String safeName = UUID.randomUUID() + "-" + original.replaceAll("[^a-zA-Z0-9._-]", "_");
            Path target = targetDir.resolve(safeName);
            file.transferTo(target);
            return "/uploads/" + subfolder + "/" + safeName;
        } catch (IOException e) {
            throw new CatalogException("Could not store file: " + e.getMessage());
        }
    }

    /**
     * Best-effort delete of a previously-stored file, given the URL
     * {@link #store} returned. Silently does nothing for anything that
     * isn't one of our own "/uploads/..." URLs (e.g. the shipped mock
     * cover art under /images/covers) and never throws - a stray file left
     * on disk is not worth failing a song/account deletion over.
     */
    public void delete(String storedUrl) {
        if (storedUrl == null || !storedUrl.startsWith("/uploads/")) {
            return;
        }
        try {
            Path target = Path.of(uploadDir, storedUrl.substring("/uploads/".length()));
            if (target.normalize().startsWith(Path.of(uploadDir).normalize())) {
                Files.deleteIfExists(target);
            }
        } catch (IOException ignored) {
            // best-effort cleanup only
        }
    }
}
