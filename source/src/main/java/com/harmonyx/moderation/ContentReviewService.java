package com.harmonyx.moderation;

import com.harmonyx.catalog.Song;
import com.harmonyx.catalog.SongRepository;
import com.harmonyx.catalog.SongStatus;
import com.harmonyx.mail.EmailService;
import com.harmonyx.notification.NotificationService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** UC-05 Review and Approve Music + PBI-13/14/15 (Rameen's part). */
@Service
@RequiredArgsConstructor
public class ContentReviewService {

    private final SongRepository songRepository;
    private final CommentRepository commentRepository;
    private final EmailService emailService;
    private final NotificationService notificationService;

    public List<Song> pendingSongs() {
        return songRepository.findByStatus(SongStatus.PENDING_APPROVAL);
    }

    @Transactional
    public void approve(Long songId, String note) {
        Song song = getSong(songId);
        song.setStatus(SongStatus.APPROVED);
        song.setReviewNote(note);
        songRepository.save(song);
        notifyArtist(song, "Your track was approved", "\"" + song.getTitle() + "\" is now live on HarmonyX.");
    }

    @Transactional
    public void requestChanges(Long songId, String note) {
        Song song = getSong(songId);
        song.setStatus(SongStatus.CHANGES_REQUESTED);
        song.setReviewNote(note);
        songRepository.save(song);
        notifyArtist(song, "Changes requested for your track", note);
    }

    @Transactional
    public void reject(Long songId, String reason) {
        Song song = getSong(songId);
        song.setStatus(SongStatus.REJECTED);
        song.setReviewNote(reason);
        songRepository.save(song);
        notifyArtist(song, "Your track was rejected", reason);
    }

    /** PBI-14 Copyright Content Removal: reject an already-approved track. */
    @Transactional
    public void removeForCopyright(Long songId, String reason) {
        Song song = getSong(songId);
        song.setStatus(SongStatus.REJECTED);
        song.setReviewNote("Copyright removal: " + reason);
        songRepository.save(song);
        notifyArtist(song, "Your track was removed for copyright reasons", reason);
    }

    private void notifyArtist(Song song, String subject, String body) {
        emailService.sendNotification(song.getArtist().getUser().getEmail(), subject, body);
        notificationService.notify(song.getArtist().getUser(), subject + " — " + song.getTitle(),
                "/artist/dashboard");
    }

    private Song getSong(Long id) {
        return songRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Song not found"));
    }

    // ---- PBI-15 Comment Moderation ----

    public List<Comment> reportedComments() {
        return commentRepository.findByStatus(CommentStatus.REPORTED);
    }

    @Transactional
    public void reportComment(Long commentId) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new IllegalArgumentException("Comment not found"));
        comment.setStatus(CommentStatus.REPORTED);
        commentRepository.save(comment);
    }

    @Transactional
    public void removeComment(Long commentId) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new IllegalArgumentException("Comment not found"));
        comment.setStatus(CommentStatus.REMOVED);
        commentRepository.save(comment);
    }

    @Transactional
    public void approveComment(Long commentId) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new IllegalArgumentException("Comment not found"));
        comment.setStatus(CommentStatus.ACTIVE);
        commentRepository.save(comment);
    }
}
