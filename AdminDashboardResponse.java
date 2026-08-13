package com.trek.dto.response;

import lombok.*;

import java.util.List;
import java.util.Map;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class AdminDashboardResponse {
    private long totalUsers;
    private long totalSearches;
    private long totalBookmarks;
    private double cacheHitRatio;
    private long cacheHits;
    private long cacheMisses;
    private long cacheEvictions;
    private int cacheSize;
    private int cacheCapacity;
    private List<KeywordFrequency> topKeywords;
    private List<KeywordFrequency> trendingKeywords;
    private Map<String, Long> searchesByDay;
    private int trieWordCount;

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class KeywordFrequency {
        private String keyword;
        private long count;
    }
}
