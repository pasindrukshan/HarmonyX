package com.harmonyx.recommendation;

import com.harmonyx.catalog.Song;
import com.harmonyx.user.User;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PlayHistoryRepository extends JpaRepository<PlayHistory, Long> {
    List<PlayHistory> findTop20ByListenerOrderByPlayedAtDesc(User listener);

    void deleteBySong(Song song);
}
