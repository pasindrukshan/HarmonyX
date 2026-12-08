package com.harmonyx.moderation;

import com.harmonyx.catalog.Song;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CommentRepository extends JpaRepository<Comment, Long> {
    List<Comment> findBySongAndStatus(Song song, CommentStatus status);

    List<Comment> findByStatus(CommentStatus status);
}
