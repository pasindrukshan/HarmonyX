package com.harmonyx.review;

import com.harmonyx.catalog.Song;
import com.harmonyx.user.User;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SongReviewRepository extends JpaRepository<SongReview, Long> {

    List<SongReview> findBySongAndStatus(Song song, ReviewStatus status);

    List<SongReview> findByStatusOrderByCreatedAtAsc(ReviewStatus status);

    Optional<SongReview> findBySongAndReviewer(Song song, User reviewer);

    List<SongReview> findByReviewer(User reviewer);

    long countByStatus(ReviewStatus status);

    void deleteBySong(Song song);
}
