package com.harmonyx.playlist;

import com.harmonyx.catalog.Song;
import com.harmonyx.user.User;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PlaylistRepository extends JpaRepository<Playlist, Long> {
    List<Playlist> findByOwner(User owner);

    /** Every playlist that currently contains this song - used to pull it out of them before a delete. */
    List<Playlist> findBySongsContaining(Song song);
}
