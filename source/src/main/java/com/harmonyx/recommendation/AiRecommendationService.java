package com.harmonyx.recommendation;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import com.harmonyx.catalog.Song;
import com.harmonyx.catalog.SongRepository;
import com.harmonyx.catalog.SongStatus;
import com.harmonyx.user.User;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

/**
 * Optional "AI agent" recommendation path: hands Claude the listener's
 * recent plays and the candidate catalog (titles/artists/tags only - no
 * audio, no PII beyond what's already public) and asks it to pick and
 * explain up to 10 tracks. Off by default (harmonyx.recommendations.mode);
 * RecommendationService falls back to the tag-overlap heuristic if this
 * throws for any reason - missing key, network error, malformed reply.
 */
@Service
@Slf4j
public class AiRecommendationService {

    private static final String API_URL = "https://api.anthropic.com/v1/messages";
    private static final String ANTHROPIC_VERSION = "2023-06-01";

    private final RestClient restClient;
    private final SongRepository songRepository;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Value("${harmonyx.ai.api-key:}")
    private String apiKey;

    @Value("${harmonyx.ai.model:claude-sonnet-5}")
    private String model;

    public AiRecommendationService(SongRepository songRepository) {
        this.songRepository = songRepository;
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(10_000);
        requestFactory.setReadTimeout(20_000);
        this.restClient = RestClient.builder().requestFactory(requestFactory).build();
    }

    public boolean isConfigured() {
        return apiKey != null && !apiKey.isBlank();
    }

    public List<RecommendedSong> recommend(User listener, List<PlayHistory> recentHistory) {
        if (!isConfigured()) {
            throw new IllegalStateException("harmonyx.ai.api-key is not set");
        }

        List<Song> catalog = songRepository.findByStatus(SongStatus.APPROVED);
        if (catalog.isEmpty()) {
            return List.of();
        }

        String prompt = buildPrompt(listener, recentHistory, catalog);
        String requestBody = toJson(Map.of(
                "model", model,
                "max_tokens", 1024,
                "system", "You are HarmonyX's recommendation engine. Reply with ONLY a JSON array, "
                        + "no prose, no markdown fences. Each element: "
                        + "{\"songId\": <id>, \"reason\": \"<one short sentence>\"}. "
                        + "Pick at most 10 songs from the candidate list, best matches first.",
                "messages", List.of(Map.of("role", "user", "content", prompt))
        ));

        String responseBody = restClient.post()
                .uri(API_URL)
                .header("x-api-key", apiKey)
                .header("anthropic-version", ANTHROPIC_VERSION)
                .header("content-type", "application/json")
                .body(requestBody)
                .retrieve()
                .body(String.class);

        return parsePicks(responseBody, catalog);
    }

    private String buildPrompt(User listener, List<PlayHistory> recentHistory, List<Song> catalog) {
        StringBuilder sb = new StringBuilder();
        if (recentHistory.isEmpty()) {
            sb.append("This listener has no play history yet. Recommend a well-rounded, ")
              .append("appealing starter set from the candidates below.\n\n");
        } else {
            sb.append("This listener recently played:\n");
            for (PlayHistory h : recentHistory) {
                sb.append("- \"").append(h.getSong().getTitle()).append("\" by ")
                  .append(h.getSong().getArtist().getStageName())
                  .append(" [").append(tagNames(h.getSong())).append("]\n");
            }
            sb.append("\nRecommend tracks from the candidates below that this listener would likely enjoy next, "
                    + "excluding anything already played.\n\n");
        }
        sb.append("Candidate songs (songId | title | artist | language | tags):\n");
        for (Song s : catalog) {
            sb.append(s.getId()).append(" | ").append(s.getTitle()).append(" | ")
              .append(s.getArtist().getStageName()).append(" | ").append(s.getLanguage())
              .append(" | ").append(tagNames(s)).append("\n");
        }
        return sb.toString();
    }

    private String tagNames(Song song) {
        return song.getTags().stream().map(t -> t.getName()).collect(Collectors.joining(", "));
    }

    private List<RecommendedSong> parsePicks(String anthropicResponseJson, List<Song> catalog) {
        try {
            JsonNode root = objectMapper.readTree(anthropicResponseJson);
            String text = root.path("content").path(0).path("text").asText("");
            String jsonArray = text.substring(text.indexOf('['), text.lastIndexOf(']') + 1);

            Map<Long, Song> byId = catalog.stream().collect(Collectors.toMap(Song::getId, s -> s));
            JsonNode picks = objectMapper.readTree(jsonArray);
            List<RecommendedSong> result = new ArrayList<>();
            for (JsonNode pick : picks) {
                Song song = byId.get(pick.path("songId").asLong());
                if (song != null) {
                    result.add(new RecommendedSong(song, pick.path("reason").asText(null)));
                }
            }
            return result;
        } catch (Exception e) {
            throw new IllegalStateException("Could not parse AI recommendation response", e);
        }
    }

    private String toJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (Exception e) {
            throw new IllegalStateException("Could not serialize AI request", e);
        }
    }
}
