package com.harmonyx.recommendation;

import com.harmonyx.catalog.Song;

/**
 * One recommended track plus, when the AI engine produced it, the one-line
 * reason it picked that track. {@code reason} is null for heuristic
 * fallback results - the template only shows the "AI-powered" styling when
 * it's present.
 */
public record RecommendedSong(Song song, String reason) {

    public static RecommendedSong heuristic(Song song) {
        return new RecommendedSong(song, null);
    }
}
