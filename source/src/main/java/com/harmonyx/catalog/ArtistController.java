package com.harmonyx.catalog;

import com.harmonyx.security.CustomUserDetails;
import jakarta.validation.Valid;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/** UC-02 Upload Music Track + PBI-05/08 (Muhadh's part). */
@Controller
@RequiredArgsConstructor
public class ArtistController {

    private final ArtistService artistService;

    @GetMapping("/artist/profile")
    public String profileForm(@AuthenticationPrincipal CustomUserDetails principal, Model model) {
        model.addAttribute("artistProfileForm", new ArtistProfileForm());
        artistService.requireProfileOrNull(principal.getUser()).ifPresent(p -> model.addAttribute("existing", p));
        return "artist/profile";
    }

    @PostMapping("/artist/profile")
    public String saveProfile(@AuthenticationPrincipal CustomUserDetails principal,
                               @Valid @ModelAttribute("artistProfileForm") ArtistProfileForm form,
                               BindingResult binding, Model model) {
        if (binding.hasErrors()) {
            return "artist/profile";
        }
        artistService.createOrUpdateProfile(principal.getUser(), form);
        model.addAttribute("saved", true);
        return "artist/profile";
    }

    @GetMapping("/artist/dashboard")
    public String dashboard(@AuthenticationPrincipal CustomUserDetails principal, Model model) {
        ArtistProfile profile = artistService.requireProfile(principal.getUser());
        model.addAttribute("profile", profile);
        model.addAttribute("songs", artistService.songsFor(profile));
        model.addAttribute("albums", artistService.albumsFor(profile));
        return "artist/dashboard";
    }

    @GetMapping("/artist/upload")
    public String uploadForm(@AuthenticationPrincipal CustomUserDetails principal, Model model) {
        ArtistProfile profile = artistService.requireProfile(principal.getUser());
        model.addAttribute("albums", artistService.albumsFor(profile));
        model.addAttribute("songUploadForm", new SongUploadForm());
        return "artist/upload";
    }

    @PostMapping("/artist/upload")
    public String upload(@AuthenticationPrincipal CustomUserDetails principal,
                          @Valid @ModelAttribute("songUploadForm") SongUploadForm form,
                          BindingResult binding, Model model) {
        ArtistProfile profile = artistService.requireProfile(principal.getUser());
        if (binding.hasErrors()) {
            model.addAttribute("albums", artistService.albumsFor(profile));
            return "artist/upload";
        }
        artistService.uploadSong(profile, form);
        return "redirect:/artist/dashboard?uploaded=1";
    }

    @GetMapping("/artist/songs/{id}/edit")
    public String editForm(@PathVariable Long id, @AuthenticationPrincipal CustomUserDetails principal, Model model) {
        ArtistProfile profile = artistService.requireProfile(principal.getUser());
        Song song = artistService.requireOwnedSong(profile, id);

        SongUploadForm form = new SongUploadForm();
        form.setTitle(song.getTitle());
        form.setLanguage(song.getLanguage());
        form.setLyrics(song.getLyrics());
        form.setAlbumId(song.getAlbum() == null ? null : song.getAlbum().getId());
        form.setTagNames(song.getTags().stream().map(Tag::getName).collect(Collectors.joining(", ")));

        model.addAttribute("song", song);
        model.addAttribute("albums", artistService.albumsFor(profile));
        model.addAttribute("songUploadForm", form);
        return "artist/edit-song";
    }

    @PostMapping("/artist/songs/{id}/edit")
    public String edit(@PathVariable Long id, @AuthenticationPrincipal CustomUserDetails principal,
                        @Valid @ModelAttribute("songUploadForm") SongUploadForm form,
                        BindingResult binding, Model model) {
        ArtistProfile profile = artistService.requireProfile(principal.getUser());
        if (binding.hasErrors()) {
            model.addAttribute("song", artistService.requireOwnedSong(profile, id));
            model.addAttribute("albums", artistService.albumsFor(profile));
            return "artist/edit-song";
        }
        artistService.editSong(profile, id, form);
        return "redirect:/artist/dashboard?updated=1";
    }

    @PostMapping("/artist/songs/{id}/delete")
    public String delete(@PathVariable Long id, @AuthenticationPrincipal CustomUserDetails principal) {
        ArtistProfile profile = artistService.requireProfile(principal.getUser());
        artistService.deleteSong(profile, id);
        return "redirect:/artist/dashboard?deleted=1";
    }

    @PostMapping("/artist/albums")
    public String createAlbum(@AuthenticationPrincipal CustomUserDetails principal,
                               @RequestParam String title, @RequestParam(required = false) String coverImageUrl) {
        ArtistProfile profile = artistService.requireProfile(principal.getUser());
        artistService.createAlbum(profile, title, coverImageUrl);
        return "redirect:/artist/dashboard";
    }
}
