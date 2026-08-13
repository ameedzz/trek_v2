package com.trek.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.trek.dto.response.RedditPostResponse;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RedditApiService {

    private static final Logger log = LoggerFactory.getLogger(RedditApiService.class);

    private final WebClient.Builder webClientBuilder;

    @Value("${reddit.api.base-url}")
    private String baseUrl;

    @Value("${reddit.api.user-agent}")
    private String userAgent;

    /**
     * Search Reddit posts by keyword across all subreddits.
     */
    public List<RedditPostResponse> searchByKeyword(String keyword, int limit) {
        String url = baseUrl + "/search.json?q=" + encode(keyword) + "&limit=" + limit + "&sort=relevance";
        return fetchPosts(url);
    }

    /**
     * Search posts within a specific subreddit.
     */
    public List<RedditPostResponse> searchBySubreddit(String subreddit, String keyword, int limit) {
        String url;
        if (keyword != null && !keyword.isBlank()) {
            url = baseUrl + "/r/" + encode(subreddit) + "/search.json?q=" + encode(keyword)
                + "&restrict_sr=true&limit=" + limit;
        } else {
            url = baseUrl + "/r/" + encode(subreddit) + "/hot.json?limit=" + limit;
        }
        return fetchPosts(url);
    }

    /**
     * Search posts by author (user).
     */
    public List<RedditPostResponse> searchByAuthor(String author, int limit) {
        String url = baseUrl + "/user/" + encode(author) + "/submitted.json?limit=" + limit;
        return fetchPosts(url);
    }

    // ─── Private ──────────────────────────────────────────────────────────────

    private List<RedditPostResponse> fetchPosts(String url) {
        log.info("[RedditAPI] Fetching: {}", url);
        try {
            JsonNode root = webClientBuilder.build()
                .get()
                .uri(url)
                .header("User-Agent", userAgent)
                .retrieve()
                .bodyToMono(JsonNode.class)
                .block();

            return parsePosts(root);
        } catch (Exception e) {
            log.error("[RedditAPI] Error fetching posts: {}", e.getMessage());
            return List.of();
        }
    }

    private List<RedditPostResponse> parsePosts(JsonNode root) {
        List<RedditPostResponse> posts = new ArrayList<>();
        if (root == null) return posts;

        JsonNode data = root.path("data").path("children");
        if (data.isMissingNode()) return posts;

        for (JsonNode child : data) {
            JsonNode postData = child.path("data");
            if (postData.isMissingNode()) continue;

            posts.add(RedditPostResponse.builder()
                .redditId(postData.path("id").asText())
                .title(postData.path("title").asText())
                .subreddit(postData.path("subreddit").asText())
                .author(postData.path("author").asText())
                .upvotes(postData.path("ups").asInt())
                .commentCount(postData.path("num_comments").asInt())
                .url(postData.path("url").asText())
                .permalink("https://reddit.com" + postData.path("permalink").asText())
                .selftext(postData.path("selftext").asText(""))
                .createdUtc((long) postData.path("created_utc").asDouble())
                .build());
        }

        log.debug("[RedditAPI] Parsed {} posts", posts.size());
        return posts;
    }

    private String encode(String value) {
        return java.net.URLEncoder.encode(value, java.nio.charset.StandardCharsets.UTF_8);
    }
}
