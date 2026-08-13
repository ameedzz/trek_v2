package com.trek.util.ranking;

import com.trek.dto.response.RedditPostResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;

/**
 * Search Ranking Engine using a Max-Heap (PriorityQueue).
 *
 * Ranking formula:
 *   score = (upvotes × 0.5) + (comments × 0.3) + (recencyScore × 0.2)
 *
 * Recency score is calculated as:
 *   recencyScore = max(0, 1000 - hoursOld)   [decays over ~41 days]
 *
 * Time Complexity: O(n log n) for ranking n posts.
 */
@Component
public class RankingEngine {

    private static final Logger log = LoggerFactory.getLogger(RankingEngine.class);

    private static final double UPVOTE_WEIGHT   = 0.5;
    private static final double COMMENT_WEIGHT  = 0.3;
    private static final double RECENCY_WEIGHT  = 0.2;
    private static final double RECENCY_DECAY   = 1000.0; // max recency points

    /**
     * Rank a list of Reddit posts using a Max-Heap.
     * Returns the list sorted by computed score descending.
     */
    public List<RedditPostResponse> rank(List<RedditPostResponse> posts) {
        if (posts == null || posts.isEmpty()) return List.of();

        // Max-heap: higher score = higher priority
        PriorityQueue<ScoredPost> maxHeap = new PriorityQueue<>(
            Comparator.comparingDouble(ScoredPost::score).reversed()
        );

        long nowSeconds = Instant.now().getEpochSecond();

        for (RedditPostResponse post : posts) {
            double score = computeScore(post, nowSeconds);
            post.setRankScore(score);
            maxHeap.offer(new ScoredPost(post, score));
        }

        List<RedditPostResponse> ranked = new ArrayList<>(maxHeap.size());
        while (!maxHeap.isEmpty()) {
            ranked.add(maxHeap.poll().post());
        }

        log.debug("[RankingEngine] Ranked {} posts. Top post score={:.2f}",
                  ranked.size(), ranked.isEmpty() ? 0 : ranked.get(0).getRankScore());

        return ranked;
    }

    /**
     * Compute ranking score for a single post.
     */
    public double computeScore(RedditPostResponse post, long nowSeconds) {
        double upvoteScore  = post.getUpvotes() * UPVOTE_WEIGHT;
        double commentScore = post.getCommentCount() * COMMENT_WEIGHT;
        double recencyScore = calculateRecencyScore(post.getCreatedUtc(), nowSeconds) * RECENCY_WEIGHT;
        double total = upvoteScore + commentScore + recencyScore;

        log.debug("[RankingEngine] Post '{}' → upvote={:.1f} comment={:.1f} recency={:.1f} total={:.2f}",
                  post.getTitle(), upvoteScore, commentScore, recencyScore, total);

        return total;
    }

    /**
     * Recency score decreases as the post ages.
     * Posts under 1 hour old get full RECENCY_DECAY points.
     * Score floors at 0 after ~41 days.
     */
    private double calculateRecencyScore(long createdUtcSeconds, long nowSeconds) {
        long hoursOld = (nowSeconds - createdUtcSeconds) / 3600;
        return Math.max(0, RECENCY_DECAY - hoursOld);
    }

    private record ScoredPost(RedditPostResponse post, double score) {}
}
