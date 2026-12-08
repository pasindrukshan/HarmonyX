package com.harmonyx.catalog;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SongRepository extends JpaRepository<Song, Long> {

    List<Song> findByStatus(SongStatus status);

    List<Song> findByArtist(ArtistProfile artist);

    long countByStatus(SongStatus status);

    List<Song> findTop10ByStatusOrderByPlayCountDesc(SongStatus status);

    List<Song> findByStatusAndTitleContainingIgnoreCase(SongStatus status, String title);
}
