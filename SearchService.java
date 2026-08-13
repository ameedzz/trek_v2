package com.trek.service.impl;

import com.trek.dto.response.RedditPostResponse;
import com.trek.entity.SearchHistory;
import com.trek.entity.TrendingKeyword;
import com.trek.entity.User;
import com.trek.repository.BookmarkRepository;
import com.trek.repository.SearchHistoryRepository;
import com.trek.repository.TrendingKeywordRepository;
import com.trek.repository.UserRepository;
import com.trek.util.cache.RedditLRUCache;
import com.trek.util.ranking.RankingEngine;
import com.trek.util.trie.SearchTrie;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@RequiredArgsConstructor
public class SearchService {

    private static final Logger log = LoggerFactory.getLogger(SearchService.class);
    private static final int DEFAULT_LIMIT = 25;

    private final RedditApiService redditApiService;
    private final RankingEngine rankingEngine;
    private final SearchTrie searchTrie;
    private final RedditLRUCache<String, List<RedditPostResponse>> lruCache;
    private final SearchHistoryRepository searchHistoryRepo;
    private final TrendingKeywordRepository trendingKeywordRepo;
    private final BookmarkRepository bookmarkRepo;
    private final UserRepository userRepository;

    /**
     * Main search entry point.
     * Checks LRU cache first; falls back to Reddit API if miss.
     */
    @Transactional
    public List<RedditPostResponse> search(String keyword, String subreddit,
                                           String author, Long userId) {
        String cacheKey = buildCacheKey(keyword, subreddit, author);

        // 1 – Cache lookup
        List<RedditPostResponse> cached = lruCache.get(cacheKey);
        if (cached != null) {
            log.info("[Search] Cache HIT for key='{}'", cacheKey);
            return markBookmarked(cached, userId);
        }

        // 2 – Fetch from Reddit API
        List<RedditPostResponse> results;
        if (subreddit != null && !subreddit.isBlank()) {
            results = redditApiService.searchBySubreddit(subreddit, keyword, DEFAULT_LIMIT);
        } else if (author != null && !author.isBlank()) {
            results = redditApiService.searchByAuthor(author, DEFAULT_LIMIT);
        } else {
            results = redditApiService.searchByKeyword(keyword, DEFAULT_LIMIT);
        }

        // 3 – Rank results
        results = rankingEngine.rank(results);

        // 4 – Cache results
        lruCache.put(cacheKey, results);

        // 5 – Record analytics (async-safe within transaction)
        String term = keyword != null ? keyword : (subreddit != null ? subreddit : author);
        recordSearch(term, subreddit, author, userId, results.size());

        return markBookmarked(results, userId);
    }

    /**
     * Return autocomplete suggestions from Trie.
     */
    public List<String> getSuggestions(String prefix) {
        return searchTrie.getSuggestions(prefix);
    }

    /**
     * Return the user's search history.
     */
    public List<SearchHistory> getUserSearchHistory(Long userId) {
        return searchHistoryRepo.findByUserIdOrderBySearchedAtDesc(userId);
    }

    /**
     * Return simple recommendations based on the user's last searches.
     */
    public Map<String, List<String>> getRecommendations(Long userId) {
        List<SearchHistory> history = searchHistoryRepo
            .findByUserIdOrderBySearchedAtDesc(userId);

        // Gather the last 5 unique terms
        Set<String> recentTerms = new LinkedHashSet<>();
        for (SearchHistory h : history) {
            recentTerms.add(h.getKeyword().toLowerCase());
            if (recentTerms.size() >= 5) break;
        }

        // Build Trie suggestions for each term → related keywords
        List<String> relatedKeywords = new ArrayList<>();
        List<String> relatedSubreddits = new ArrayList<>();

        for (String term : recentTerms) {
            // Keyword suggestions via Trie
            List<String> suggestions = searchTrie.getSuggestions(term);
            suggestions.stream()
                .filter(s -> !s.equals(term))
                .forEach(relatedKeywords::add);

            // Subreddit recommendations (simple heuristic mapping)
            relatedSubreddits.addAll(suggestSubreddits(term));
        }

        // Deduplicate
        List<String> keywords   = new ArrayList<>(new LinkedHashSet<>(relatedKeywords)).subList(0,
            Math.min(8, relatedKeywords.size()));
        List<String> subreddits = new ArrayList<>(new LinkedHashSet<>(relatedSubreddits)).subList(0,
            Math.min(6, relatedSubreddits.size()));

        Map<String, List<String>> recommendations = new HashMap<>();
        recommendations.put("keywords",   keywords);
        recommendations.put("subreddits", subreddits);
        return recommendations;
    }

    // ─── Private helpers ─────────────────────────────────────────────────────

    private void recordSearch(String keyword, String subreddit, String author,
                              Long userId, int resultCount) {
        if (keyword == null || keyword.isBlank()) return;

        User user = userRepository.findById(userId).orElse(null);
        if (user == null) return;

        // Save search history
        SearchHistory history = SearchHistory.builder()
            .user(user)
            .keyword(keyword)
            .subreddit(subreddit)
            .author(author)
            .searchType(subreddit != null ? "SUBREDDIT" : author != null ? "AUTHOR" : "KEYWORD")
            .resultCount(resultCount)
            .build();
        searchHistoryRepo.save(history);

        // Update trending keyword
        trendingKeywordRepo.findByKeyword(keyword.toLowerCase())
            .ifPresentOrElse(
                tk -> {
                    tk.setSearchCount(tk.getSearchCount() + 1);
                    trendingKeywordRepo.save(tk);
                },
                () -> trendingKeywordRepo.save(
                    TrendingKeyword.builder()
                        .keyword(keyword.toLowerCase())
                        .searchCount(1L)
                        .build())
            );

        // Insert into Trie for autocomplete
        searchTrie.insert(keyword.toLowerCase());

        log.debug("[Search] Recorded search: keyword='{}' userId={}", keyword, userId);
    }

    private List<RedditPostResponse> markBookmarked(List<RedditPostResponse> posts, Long userId) {
        if (userId == null) return posts;
        posts.forEach(p ->
            p.setBookmarked(bookmarkRepo.existsByUserIdAndRedditPostId(userId, p.getRedditId()))
        );
        return posts;
    }

    private String buildCacheKey(String keyword, String subreddit, String author) {
        return String.format("kw:%s|sr:%s|au:%s",
            keyword  != null ? keyword.toLowerCase()  : "",
            subreddit != null ? subreddit.toLowerCase() : "",
            author   != null ? author.toLowerCase()   : ""
        );
    }

    private List<String> suggestSubreddits(String term) {
        // Simple keyword → subreddit heuristic mapping
        Map<String, List<String>> subredditMap = Map.of(
            "machine learning", List.of("MachineLearning", "learnmachinelearning", "deeplearning"),
            "python",           List.of("Python", "learnpython", "djangolearners"),
            "java",             List.of("java", "learnjava", "SpringBoot"),
            "react",            List.of("reactjs", "webdev", "javascript"),
            "data",             List.of("datascience", "datasets", "dataengineering"),
            "game",             List.of("gamedev", "gaming", "indiegaming"),
            "startup",          List.of("startups", "entrepreneur", "SideProject"),
            "ai",               List.of("artificial", "OpenAI", "ChatGPT")
        );

        for (Map.Entry<String, List<String>> entry : subredditMap.entrySet()) {
            if (term.contains(entry.getKey()) || entry.getKey().contains(term)) {
                return entry.getValue();
            }
        }
        return List.of("programming", "technology", "science");
    }
}
