package com.harmonyx.playlist;

import com.harmonyx.security.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/** UC-03 Manage Playlist (Muneer's part). Login-gated per PBI-24. */
@Controller
@RequiredArgsConstructor
public class PlaylistController {

    private final PlaylistService playlistService;

    @GetMapping("/playlists")
    public String myPlaylists(@AuthenticationPrincipal CustomUserDetails principal, Model model) {
        model.addAttribute("playlists", playlistService.myPlaylists(principal.getUser()));
        return "playlist/list";
    }

    @PostMapping("/playlists")
    public String create(@AuthenticationPrincipal CustomUserDetails principal,
                          @RequestParam String name, @RequestParam(required = false) String description,
                          @RequestParam(defaultValue = "false") boolean isPublic) {
        playlistService.create(principal.getUser(), name, description, isPublic);
        return "redirect:/playlists";
    }

    @GetMapping("/playlists/{id}")
    public String view(@PathVariable Long id, @AuthenticationPrincipal CustomUserDetails principal, Model model) {
        Playlist playlist = playlistService.myPlaylists(principal.getUser()).stream()
                .filter(p -> p.getId().equals(id)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Playlist not found"));
        model.addAttribute("playlist", playlist);
        return "playlist/detail";
    }

    @PostMapping("/playlists/{id}/edit")
    public String edit(@PathVariable Long id, @AuthenticationPrincipal CustomUserDetails principal,
                        @RequestParam String name, @RequestParam(required = false) String description,
                        @RequestParam(defaultValue = "false") boolean isPublic) {
        playlistService.update(id, principal.getUser(), name, description, isPublic);
        return "redirect:/playlists/" + id;
    }

    @PostMapping("/playlists/{id}/songs")
    public String addSong(@PathVariable Long id, @RequestParam Long songId,
                           @AuthenticationPrincipal CustomUserDetails principal) {
        playlistService.addSong(id, songId, principal.getUser());
        return "redirect:/playlists/" + id;
    }

    @PostMapping("/playlists/{id}/songs/{songId}/remove")
    public String removeSong(@PathVariable Long id, @PathVariable Long songId,
                              @AuthenticationPrincipal CustomUserDetails principal) {
        playlistService.removeSong(id, songId, principal.getUser());
        return "redirect:/playlists/" + id;
    }

    @PostMapping("/playlists/{id}/delete")
    public String delete(@PathVariable Long id, @AuthenticationPrincipal CustomUserDetails principal) {
        playlistService.delete(id, principal.getUser());
        return "redirect:/playlists";
    }
}
