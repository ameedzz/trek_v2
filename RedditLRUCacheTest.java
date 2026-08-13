package com.trek.util;

import com.trek.util.cache.RedditLRUCache;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("RedditLRUCache Unit Tests")
class RedditLRUCacheTest {

    private RedditLRUCache<String, String> cache;

    @BeforeEach
    void setUp() {
        cache = new RedditLRUCache<>(3); // capacity of 3
    }

    @Test
    @DisplayName("Put and get should work")
    void putAndGet() {
        cache.put("key1", "value1");
        assertThat(cache.get("key1")).isEqualTo("value1");
    }

    @Test
    @DisplayName("Cache miss returns null")
    void cacheMiss() {
        assertThat(cache.get("missing")).isNull();
    }

    @Test
    @DisplayName("LRU eviction: oldest unused entry is removed when over capacity")
    void lruEviction() {
        cache.put("a", "1");
        cache.put("b", "2");
        cache.put("c", "3");

        // Access "a" to make it recently used
        cache.get("a");

        // "b" is now LRU → should be evicted when "d" is inserted
        cache.put("d", "4");

        assertThat(cache.get("a")).isEqualTo("1");  // still in cache
        assertThat(cache.get("c")).isEqualTo("3");  // still in cache
        assertThat(cache.get("d")).isEqualTo("4");  // newly added
        assertThat(cache.get("b")).isNull();         // evicted
    }

    @Test
    @DisplayName("Hit and miss counters are tracked correctly")
    void metrics() {
        cache.put("x", "val");
        cache.get("x");       // hit
        cache.get("x");       // hit
        cache.get("missing"); // miss

        assertThat(cache.getHitCount()).isEqualTo(2);
        assertThat(cache.getMissCount()).isEqualTo(1);
        assertThat(cache.getHitRatio()).isCloseTo(66.6, org.assertj.core.data.Offset.offset(0.5));
    }

    @Test
    @DisplayName("Clear removes all entries")
    void clearCache() {
        cache.put("a", "1");
        cache.put("b", "2");
        cache.clear();
        assertThat(cache.size()).isEqualTo(0);
        assertThat(cache.get("a")).isNull();
    }

    @Test
    @DisplayName("Invalidate removes a specific key")
    void invalidate() {
        cache.put("key", "val");
        cache.invalidate("key");
        assertThat(cache.get("key")).isNull();
    }
}
