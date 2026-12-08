package com.harmonyx.catalog;

import com.harmonyx.playlist.Playlist;
import com.harmonyx.playlist.PlaylistRepository;
import com.harmonyx.recommendation.PlayHistoryRepository;
import com.harmonyx.review.SongReviewRepository;
import com.harmonyx.user.User;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** PBI-05/06/08 (Muhadh's part): artist profile, uploads, albums. */
@Service
@RequiredArgsConstructor
public class ArtistService {

    /**
     * Abstract cover art shipped with the app (static/images/covers) so a
     * track never shows a blank tile when an artist skips artwork.
     */
    private static final String[] MOCK_COVERS = {
            "/images/covers/cover-1.svg", "/images/covers/cover-2.svg", "/images/covers/cover-3.svg",
            "/images/covers/cover-4.svg", "/images/covers/cover-5.svg", "/images/covers/cover-6.svg"
    };

    private final ArtistProfileRepository artistProfileRepository;
    private final AlbumRepository albumRepository;
    private final SongRepository songRepository;
    private final TagRepository tagRepository;
    private final FileStorageService fileStorageService;
    private final PlaylistRepository playlistRepository;
    private final SongReviewRepository songReviewRepository;
    private final PlayHistoryRepository playHistoryRepository;

    private static String defaultCoverFor(String title) {
        int index = Math.floorMod(title == null ? 0 : title.hashCode(), MOCK_COVERS.length);
        return MOCK_COVERS[index];
    }

    @Transactional
    public ArtistProfile createOrUpdateProfile(User user, ArtistProfileForm form) {
        ArtistProfile profile = artistProfileRepository.findByUser(user).orElseGet(() -> ArtistProfile.builder()
                .user(user)
                .verificationStatus(VerificationStatus.PENDING)
                .build());
        profile.setStageName(form.getStageName());
        profile.setBio(form.getBio());
        return artistProfileRepository.save(profile);
    }

    public ArtistProfile requireProfile(User user) {
        return artistProfileRepository.findByUser(user)
                .orElseThrow(() -> new CatalogException("Create your artist profile first."));
    }

    public java.util.Optional<ArtistProfile> requireProfileOrNull(User user) {
        return artistProfileRepository.findByUser(user);
    }

    @Transactional
    public Album createAlbum(ArtistProfile artist, String title, String coverImageUrl) {
        String cover = (coverImageUrl == null || coverImageUrl.isBlank()) ? defaultCoverFor(title) : coverImageUrl;
        Album album = Album.builder().artist(artist).title(title).coverImageUrl(cover).build();
        return albumRepository.save(album);
    }

    public List<Album> albumsFor(ArtistProfile artist) {
        return albumRepository.findByArtist(artist);
    }

    @Transactional
    public Song uploadSong(ArtistProfile artist, SongUploadForm form) {
        Set<Tag> tags = resolveTags(form.getTagNames());
        Album album = null;
        if (form.getAlbumId() != null) {
            album = albumRepository.findById(form.getAlbumId()).orElse(null);
        }
        String coverUrl = fileStorageService.store(form.getCoverImage(), "covers");
        Song song = Song.builder()
                .artist(artist)
                .album(album)
                .title(form.getTitle())
                .language(form.getLanguage())
                .lyrics(form.getLyrics())
                .audioFileUrl(fileStorageService.store(form.getAudioFile(), "audio"))
                .coverImageUrl(coverUrl != null ? coverUrl : defaultCoverFor(form.getTitle()))
                .tags(tags)
                .status(SongStatus.PENDING_APPROVAL)
                .build();
        return songRepository.save(song);
    }

    private Set<Tag> resolveTags(String tagNames) {
        Set<Tag> tags = new HashSet<>();
        if (tagNames == null || tagNames.isBlank()) {
            return tags;
        }
        for (String rawName : tagNames.split(",")) {
            String name = rawName.trim();
            if (name.isEmpty()) {
                continue;
            }
            Tag tag = tagRepository.findByType(TagType.GENRE).stream()
                    .filter(t -> t.getName().equalsIgnoreCase(name))
                    .findFirst()
                    .orElseGet(() -> tagRepository.save(Tag.builder().name(name).type(TagType.GENRE).build()));
            tags.add(tag);
        }
        return tags;
    }

    public List<Song> songsFor(ArtistProfile artist) {
        return songRepository.findByArtist(artist);
    }

    /** Looks up a track and checks it actually belongs to this artist - an ARTIST role alone isn't ownership. */
    public Song requireOwnedSong(ArtistProfile artist, Long songId) {
        Song song = songRepository.findById(songId)
                .orElseThrow(() -> new CatalogException("Track not found."));
        if (!song.getArtist().getId().equals(artist.getId())) {
            throw new CatalogException("You don't own this track.");
        }
        return song;
    }

    /**
     * UPDATE: edits a track's metadata and, if new files are attached,
     * replaces the audio/artwork (the old file is deleted from disk).
     * Any edit sends the track back to PENDING_APPROVAL - a changed track is
     * effectively a new submission and should be re-checked, the same
     * principle as a listener re-editing a review (PBI-04).
     */
    @Transactional
    public Song editSong(ArtistProfile artist, Long songId, SongUploadForm form) {
        Song song = requireOwnedSong(artist, songId);

        song.setTitle(form.getTitle());
        song.setLanguage(form.getLanguage());
        song.setLyrics(form.getLyrics());
        song.setTags(resolveTags(form.getTagNames()));
        song.setAlbum(form.getAlbumId() == null ? null : albumRepository.findById(form.getAlbumId()).orElse(null));

        if (form.getAudioFile() != null && !form.getAudioFile().isEmpty()) {
            fileStorageService.delete(song.getAudioFileUrl());
            song.setAudioFileUrl(fileStorageService.store(form.getAudioFile(), "audio"));
        }
        if (form.getCoverImage() != null && !form.getCoverImage().isEmpty()) {
            fileStorageService.delete(song.getCoverImageUrl());
            song.setCoverImageUrl(fileStorageService.store(form.getCoverImage(), "covers"));
        }

        song.setStatus(SongStatus.PENDING_APPROVAL);
        song.setReviewNote(null);
        return songRepository.save(song);
    }

    /**
     * DELETE: removes a track and everything that references it - pulls it
     * out of any listener's playlist, deletes its reviews and play-history
     * rows (all FK-constrained against song_id), then the audio/artwork
     * files and finally the song row itself.
     */
    @Transactional
    public void deleteSong(ArtistProfile artist, Long songId) {
        Song song = requireOwnedSong(artist, songId);

        for (Playlist playlist : playlistRepository.findBySongsContaining(song)) {
            playlist.getSongs().removeIf(s -> s.getId().equals(song.getId()));
            playlistRepository.save(playlist);
        }
        songReviewRepository.deleteBySong(song);
        playHistoryRepository.deleteBySong(song);

        fileStorageService.delete(song.getAudioFileUrl());
        fileStorageService.delete(song.getCoverImageUrl());

        songRepository.delete(song);
    }
}
