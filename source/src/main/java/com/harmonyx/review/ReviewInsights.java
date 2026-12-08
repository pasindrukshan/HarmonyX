package com.harmonyx.review;

import com.harmonyx.catalog.Song;
import java.util.List;

/**
 * What the Review Manager reads before a meeting: volume, approval health,
 * and which songs are actually landing with listeners - the material behind
 * "analyze reviews and recommend system improvements."
 */
public record ReviewInsights(
        long totalReviews,
        long pendingReviews,
        long approvedReviews,
        long rejectedReviews,
        double averageApprovedRating,
        List<SongRating> topRatedSongs
) {
    public record SongRating(Song song, double averageRating, long reviewCount) {}
}
