package com.harmonyx.admin;

import com.harmonyx.catalog.ArtistProfile;
import com.harmonyx.catalog.ArtistProfileRepository;
import com.harmonyx.catalog.Song;
import com.harmonyx.catalog.SongRepository;
import com.harmonyx.service.FileStorageService;
import com.harmonyx.user.User;
import com.harmonyx.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

@Controller
@RequiredArgsConstructor
public class AdminSongController {

    private final SongRepository songRepository;
    private final ArtistProfileRepository artistProfileRepository;
    private final UserRepository userRepository;
    private final FileStorageService fileStorageService;

    @GetMapping("/admin/songs/upload")
    public String showUploadForm(Model model) {
        return "admin/song-upload";
    }

    @PostMapping("/admin/songs/upload")
    public String uploadSong(
            @RequestParam String title,
            @RequestParam String artistName,
            @RequestParam MultipartFile coverImage,
            @RequestParam MultipartFile audioFile) {

        try {
            // 1. Save the files to your local uploads folder
            String coverUrl = fileStorageService.saveFile(coverImage, "covers");
            String audioUrl = fileStorageService.saveFile(audioFile, "audio");

            // 2. Find the artist by stage name, or auto-create them if they don't exist
            String trimmedArtistName = artistName.trim();
            ArtistProfile artist = artistProfileRepository.findAll().stream()
                    .filter(a -> a.getStageName().equalsIgnoreCase(trimmedArtistName))
                    .findFirst()
                    .orElseGet(() -> {
                        // Auto-create a dummy user account required for the ArtistProfile relationship
                        String safeEmail = trimmedArtistName.toLowerCase().replaceAll("\\s+", "") + "@harmonyx.local";
                        User newUser = User.builder()
                                .email(safeEmail)
                                .password("AUTO_GENERATED")
                                .build();
                        userRepository.save(newUser);

                        // Create and save the new ArtistProfile
                        ArtistProfile newArtist = ArtistProfile.builder()
                                .user(newUser)
                                .stageName(trimmedArtistName)
                                .bio("Auto-created artist profile.")
                                .build();
                        return artistProfileRepository.save(newArtist);
                    });

            // 3. Build the song with the file URLs and save it
            Song song = Song.builder()
                    .title(title)
                    .artist(artist)
                    .coverImageUrl(coverUrl)
                    .audioFileUrl(audioUrl)
                    .build();

            songRepository.save(song);

        } catch (Exception e) {
            e.printStackTrace();
        }

        return "redirect:/browse";
    }
}