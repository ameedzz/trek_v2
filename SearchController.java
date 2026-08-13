package com.trek.controller;

import com.trek.dto.response.ApiResponse;
import com.trek.dto.response.RedditPostResponse;
import com.trek.entity.SearchHistory;
import com.trek.security.UserDetailsImpl;
import com.trek.service.impl.SearchService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/search")
@RequiredArgsConstructor
@Tag(name = "Search", description = "Reddit search engine with ranking and caching")
public class SearchController {

    private final SearchService searchService;

    @GetMapping
    @Operation(summary = "Search Reddit posts",
               description = "Search by keyword, subreddit, or author. Results are cached and ranked.")
    public ResponseEntity<ApiResponse<List<RedditPostResponse>>> search(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String subreddit,
            @RequestParam(required = false) String author,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {

        List<RedditPostResponse> results =
            searchService.search(keyword, subreddit, author, userDetails.getId());
        return ResponseEntity.ok(ApiResponse.success(results));
    }

    @GetMapping("/suggestions")
    @Operation(summary = "Get autocomplete suggestions via Trie")
    public ResponseEntity<ApiResponse<List<String>>> suggestions(
            @RequestParam String prefix) {
        List<String> suggestions = searchService.getSuggestions(prefix);
        return ResponseEntity.ok(ApiResponse.success(suggestions));
    }

    @GetMapping("/history")
    @Operation(summary = "Get current user's search history")
    public ResponseEntity<ApiResponse<List<SearchHistory>>> history(
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        List<SearchHistory> history = searchService.getUserSearchHistory(userDetails.getId());
        return ResponseEntity.ok(ApiResponse.success(history));
    }

    @GetMapping("/recommendations")
    @Operation(summary = "Get personalized search recommendations")
    public ResponseEntity<ApiResponse<Map<String, List<String>>>> recommendations(
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        Map<String, List<String>> recs = searchService.getRecommendations(userDetails.getId());
        return ResponseEntity.ok(ApiResponse.success(recs));
    }
}
