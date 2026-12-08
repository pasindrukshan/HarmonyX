package com.harmonyx.playlist;

import com.harmonyx.catalog.Song;
import com.harmonyx.catalog.SongRepository;
import com.harmonyx.user.User;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** UC-03 Manage Playlist (Muneer's part). */
@Service
@RequiredArgsConstructor
public class PlaylistService {

    private final PlaylistRepository playlistRepository;
    private final SongRepository songRepository;

    public List<Playlist> myPlaylists(User owner) {
        return playlistRepository.findByOwner(owner);
    }

    @Transactional
    public Playlist create(User owner, String name, String description, boolean isPublic) {
        Playlist playlist = Playlist.builder()
                .owner(owner).name(name).description(description).isPublic(isPublic).build();
        return playlistRepository.save(playlist);
    }

    /** UC-03 step 10 - rename, re-describe, or flip public/private on an existing playlist. */
    @Transactional
    public void update(Long playlistId, User requester, String name, String description, boolean isPublic) {
        Playlist playlist = ownedPlaylist(playlistId, requester);
        playlist.setName(name);
        playlist.setDescription(description);
        playlist.setPublic(isPublic);
        playlistRepository.save(playlist);
    }

    @Transactional
    public void addSong(Long playlistId, Long songId, User requester) {
        Playlist playlist = ownedPlaylist(playlistId, requester);
        Song song = songRepository.findById(songId)
                .orElseThrow(() -> new IllegalArgumentException("Song not found"));
        if (!playlist.getSongs().contains(song)) {
            playlist.getSongs().add(song);
            playlistRepository.save(playlist);
        }
    }

    @Transactional
    public void removeSong(Long playlistId, Long songId, User requester) {
        Playlist playlist = ownedPlaylist(playlistId, requester);
        playlist.getSongs().removeIf(s -> s.getId().equals(songId));
        playlistRepository.save(playlist);
    }

    @Transactional
    public void delete(Long playlistId, User requester) {
        Playlist playlist = ownedPlaylist(playlistId, requester);
        playlistRepository.delete(playlist);
    }

    private Playlist ownedPlaylist(Long id, User requester) {
        Playlist playlist = playlistRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Playlist not found"));
        if (!playlist.getOwner().getId().equals(requester.getId())) {
            // E2 - Unauthorized modification
            throw new IllegalStateException("You do not own this playlist.");
        }
        return playlist;
    }
}
