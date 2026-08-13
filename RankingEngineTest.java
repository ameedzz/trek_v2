package com.trek.util;

import com.trek.dto.response.RedditPostResponse;
import com.trek.util.ranking.RankingEngine;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("RankingEngine Unit Tests")
class RankingEngineTest {

    private RankingEngine rankingEngine;

    @BeforeEach
    void setUp() {
        rankingEngine = new RankingEngine();
    }

    @Test
    @DisplayName("Posts with higher upvotes rank higher")
    void upvoteRanking() {
        long now = Instant.now().getEpochSecond();

        RedditPostResponse lowVotes  = post("low",  100, 10, now);
        RedditPostResponse highVotes = post("high", 10000, 10, now);

        List<RedditPostResponse> ranked = rankingEngine.rank(List.of(lowVotes, highVotes));
        assertThat(ranked.get(0).getTitle()).isEqualTo("high");
    }

    @Test
    @DisplayName("Newer posts rank higher when upvotes are equal")
    void recencyRanking() {
        long now     = Instant.now().getEpochSecond();
        long dayOld  = now - (24 * 3600);
        long weekOld = now - (7 * 24 * 3600);

        RedditPostResponse recent = post("recent", 100, 10, now);
        RedditPostResponse old    = post("old",    100, 10, weekOld);

        List<RedditPostResponse> ranked = rankingEngine.rank(List.of(old, recent));
        assertThat(ranked.get(0).getTitle()).isEqualTo("recent");
    }

    @Test
    @DisplayName("Empty list returns empty list")
    void emptyInput() {
        assertThat(rankingEngine.rank(List.of())).isEmpty();
        assertThat(rankingEngine.rank(null)).isEmpty();
    }

    @Test
    @DisplayName("Rank score is set on each post")
    void rankScoreIsSet() {
        long now = Instant.now().getEpochSecond();
        RedditPostResponse p = post("test", 500, 50, now);
        List<RedditPostResponse> ranked = rankingEngine.rank(List.of(p));
        assertThat(ranked.get(0).getRankScore()).isGreaterThan(0);
    }

    private RedditPostResponse post(String title, int upvotes, int comments, long createdUtc) {
        return RedditPostResponse.builder()
            .title(title)
            .upvotes(upvotes)
            .commentCount(comments)
            .createdUtc(createdUtc)
            .build();
    }
}
