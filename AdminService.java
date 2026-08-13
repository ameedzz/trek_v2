package com.trek.service.impl;

import com.trek.dto.response.AdminDashboardResponse;
import com.trek.repository.BookmarkRepository;
import com.trek.repository.SearchHistoryRepository;
import com.trek.repository.TrendingKeywordRepository;
import com.trek.repository.UserRepository;
import com.trek.util.cache.RedditLRUCache;
import com.trek.util.trie.SearchTrie;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final UserRepository userRepository;
    private final SearchHistoryRepository searchHistoryRepository;
    private final BookmarkRepository bookmarkRepository;
    private final TrendingKeywordRepository trendingKeywordRepository;
    private final RedditLRUCache<String, ?> lruCache;
    private final SearchTrie searchTrie;

    public AdminDashboardResponse getDashboard() {
        RedditLRUCache.CacheMetrics cacheMetrics = lruCache.getMetrics();

        // Top 10 searched keywords (from DB analytics)
        List<Object[]> topKwRaw = searchHistoryRepository.findTopKeywords();
        List<AdminDashboardResponse.KeywordFrequency> topKeywords = topKwRaw.stream()
            .map(row -> AdminDashboardResponse.KeywordFrequency.builder()
                .keyword((String) row[0])
                .count((Long) row[1])
                .build())
            .collect(Collectors.toList());

        // Trending keywords (from TrendingKeyword table)
        List<AdminDashboardResponse.KeywordFrequency> trending =
            trendingKeywordRepository.findTop10ByOrderBySearchCountDesc().stream()
                .map(tk -> AdminDashboardResponse.KeywordFrequency.builder()
                    .keyword(tk.getKeyword())
                    .count(tk.getSearchCount())
                    .build())
                .collect(Collectors.toList());

        // Searches by day (last 7 days)
        Map<String, Long> searchesByDay = new HashMap<>();
        searchHistoryRepository.findSearchesByDay()
            .forEach(row -> searchesByDay.put(row[0].toString(), (Long) row[1]));

        return AdminDashboardResponse.builder()
            .totalUsers(userRepository.count())
            .totalSearches(searchHistoryRepository.count())
            .totalBookmarks(bookmarkRepository.count())
            .cacheHitRatio(cacheMetrics.hitRatioPercent())
            .cacheHits(cacheMetrics.hits())
            .cacheMisses(cacheMetrics.misses())
            .cacheEvictions(cacheMetrics.evictions())
            .cacheSize(cacheMetrics.currentSize())
            .cacheCapacity(cacheMetrics.capacity())
            .topKeywords(topKeywords)
            .trendingKeywords(trending)
            .searchesByDay(searchesByDay)
            .trieWordCount(searchTrie.getTotalWords())
            .build();
    }
}
