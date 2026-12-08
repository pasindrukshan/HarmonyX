package com.harmonyx.review;

import com.harmonyx.catalog.Song;
import com.harmonyx.mail.EmailService;
import com.harmonyx.notification.NotificationService;
import com.harmonyx.user.User;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Full CRUD for PBI-04's review feature (Premathilaka, IT25104091):
 * listeners create/read/update/delete their own review of a song; the
 * Review Manager (Role.REVIEW_MANAGER) reads the pending queue and
 * approves/rejects/removes any review, plus reads aggregate insights.
 */
@Service
@RequiredArgsConstructor
public class ReviewService {

    private static final int MIN_RATING = 1;
    private static final int MAX_RATING = 5;
    /** A song needs at least this many approved reviews to appear in "top rated". */
    private static final int MIN_REVIEWS_FOR_TOP_RATED = 1;

    private final SongReviewRepository reviewRepository;
    private final EmailService emailService;
    private final NotificationService notificationService;

    // ---- Listener-facing CRUD ----

    public List<SongReview> approvedFor(Song song) {
        return reviewRepository.findBySongAndStatus(song, ReviewStatus.APPROVED);
    }

    public SongReview ownReview(Song song, User reviewer) {
        return reviewRepository.findBySongAndReviewer(song, reviewer).orElse(null);
    }

    /** CREATE - one review per listener per song; use update() to change it. */
    @Transactional
    public SongReview submit(Song song, User reviewer, int rating, String comment) {
        if (reviewRepository.findBySongAndReviewer(song, reviewer).isPresent()) {
            throw new ReviewException("You already reviewed this track - edit your existing review instead.");
        }
        validateRating(rating);
        SongReview review = SongReview.builder()
                .song(song).reviewer(reviewer)
                .rating(rating).comment(comment)
                .status(ReviewStatus.PENDING)
                .build();
        return reviewRepository.save(review);
    }

    /** UPDATE - only the review's own author; goes back to PENDING for re-approval. */
    @Transactional
    public void update(Long reviewId, User requester, int rating, String comment) {
        SongReview review = getOrThrow(reviewId);
        requireOwner(review, requester);
        validateRating(rating);
        review.setRating(rating);
        review.setComment(comment);
        review.setStatus(ReviewStatus.PENDING);
        review.setUpdatedAt(java.time.LocalDateTime.now());
        reviewRepository.save(review);
    }

    /** DELETE - only the review's own author. */
    @Transactional
    public void deleteOwn(Long reviewId, User requester) {
        SongReview review = getOrThrow(reviewId);
        requireOwner(review, requester);
        reviewRepository.delete(review);
    }

    private void requireOwner(SongReview review, User requester) {
        if (!review.getReviewer().getId().equals(requester.getId())) {
            throw new ReviewException("You can only edit or delete your own review.");
        }
    }

    private void validateRating(int rating) {
        if (rating < MIN_RATING || rating > MAX_RATING) {
            throw new ReviewException("Rating must be between " + MIN_RATING + " and " + MAX_RATING + ".");
        }
    }

    // ---- Review Manager ----

    public List<SongReview> pendingQueue() {
        return reviewRepository.findByStatusOrderByCreatedAtAsc(ReviewStatus.PENDING);
    }

    /** READ - every review regardless of status, newest first, for the "monitor everything" view. */
    public List<SongReview> all() {
        return reviewRepository.findAll().stream()
                .sorted(Comparator.comparing(SongReview::getCreatedAt).reversed())
                .toList();
    }

    @Transactional
    public void approve(Long reviewId, String note) {
        SongReview review = getOrThrow(reviewId);
        review.setStatus(ReviewStatus.APPROVED);
        review.setModeratorNote(note);
        reviewRepository.save(review);
        emailService.sendNotification(review.getReviewer().getEmail(), "Your review was approved",
                "Your review of \"" + review.getSong().getTitle() + "\" is now visible on HarmonyX.");
        notificationService.notify(review.getReviewer(),
                "Your review of \"" + review.getSong().getTitle() + "\" was approved.",
                "/songs/" + review.getSong().getId());
    }

    @Transactional
    public void reject(Long reviewId, String note) {
        SongReview review = getOrThrow(reviewId);
        review.setStatus(ReviewStatus.REJECTED);
        review.setModeratorNote(note);
        reviewRepository.save(review);
        emailService.sendNotification(review.getReviewer().getEmail(), "Your review was not approved",
                note == null || note.isBlank() ? "It did not meet the community guidelines." : note);
        notificationService.notify(review.getReviewer(),
                "Your review of \"" + review.getSong().getTitle() + "\" was not approved"
                        + (note == null || note.isBlank() ? "." : ": " + note),
                "/songs/" + review.getSong().getId());
    }

    /** DELETE - Review Manager removing any review (e.g. abusive content found after approval). */
    @Transactional
    public void removeByManager(Long reviewId) {
        reviewRepository.delete(getOrThrow(reviewId));
    }

    private SongReview getOrThrow(Long id) {
        return reviewRepository.findById(id).orElseThrow(() -> new ReviewException("Review not found."));
    }

    // ---- Insights (feeds report/meeting discussion) ----

    public ReviewInsights insights() {
        long total = reviewRepository.count();
        long pending = reviewRepository.countByStatus(ReviewStatus.PENDING);
        long approvedCount = reviewRepository.countByStatus(ReviewStatus.APPROVED);
        long rejected = reviewRepository.countByStatus(ReviewStatus.REJECTED);

        List<SongReview> allApproved = reviewRepository.findByStatusOrderByCreatedAtAsc(ReviewStatus.APPROVED);
        double avgRating = allApproved.stream().mapToInt(SongReview::getRating).average().orElse(0.0);

        Map<Song, List<SongReview>> bySong = allApproved.stream()
                .collect(Collectors.groupingBy(SongReview::getSong));

        List<ReviewInsights.SongRating> topRated = bySong.entrySet().stream()
                .filter(e -> e.getValue().size() >= MIN_REVIEWS_FOR_TOP_RATED)
                .map(e -> new ReviewInsights.SongRating(
                        e.getKey(),
                        e.getValue().stream().mapToInt(SongReview::getRating).average().orElse(0.0),
                        e.getValue().size()))
                .sorted(Comparator.comparingDouble(ReviewInsights.SongRating::averageRating).reversed())
                .limit(5)
                .toList();

        return new ReviewInsights(total, pending, approvedCount, rejected, avgRating, topRated);
    }
}
