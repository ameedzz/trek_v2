package com.trek.util.cache;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Custom LRU (Least Recently Used) Cache backed by LinkedHashMap.
 *
 * LinkedHashMap with accessOrder=true maintains insertion/access order.
 * When capacity is exceeded, the eldest (least recently used) entry is evicted.
 *
 * Thread-safe via Collections.synchronizedMap wrapper.
 *
 * Time Complexity: O(1) get and put.
 * Space Complexity: O(capacity).
 */
@Component
public class RedditLRUCache<K, V> {

    private static final Logger log = LoggerFactory.getLogger(RedditLRUCache.class);

    private final int capacity;
    private final Map<K, V> cache;

    private final AtomicLong hitCount  = new AtomicLong(0);
    private final AtomicLong missCount = new AtomicLong(0);
    private final AtomicLong evictions = new AtomicLong(0);

    public RedditLRUCache(@Value("${app.cache.size:100}") int capacity) {
        this.capacity = capacity;

        // accessOrder=true → get() moves entry to end (most recently used)
        this.cache = Collections.synchronizedMap(
            new LinkedHashMap<K, V>(capacity, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<K, V> eldest) {
                    boolean evict = size() > capacity;
                    if (evict) {
                        evictions.incrementAndGet();
                        log.info("[LRU Cache] Evicting key: {}", eldest.getKey());
                    }
                    return evict;
                }
            }
        );

        log.info("[LRU Cache] Initialized with capacity={}", capacity);
    }

    /**
     * Retrieve a value. Increments hit or miss counter.
     */
    public V get(K key) {
        V value = cache.get(key);
        if (value != null) {
            hitCount.incrementAndGet();
            log.debug("[LRU Cache] HIT  key='{}' | hits={} misses={}", key, hitCount.get(), missCount.get());
        } else {
            missCount.incrementAndGet();
            log.debug("[LRU Cache] MISS key='{}' | hits={} misses={}", key, hitCount.get(), missCount.get());
        }
        return value;
    }

    /**
     * Put a value into the cache. Evicts LRU entry if at capacity.
     */
    public void put(K key, V value) {
        cache.put(key, value);
        log.debug("[LRU Cache] PUT  key='{}' | size={}/{}", key, cache.size(), capacity);
    }

    /**
     * Remove a specific key from cache.
     */
    public void invalidate(K key) {
        cache.remove(key);
        log.debug("[LRU Cache] INVALIDATED key='{}'", key);
    }

    /** Clear all cache entries. */
    public void clear() {
        cache.clear();
        log.info("[LRU Cache] Cleared all entries");
    }

    public boolean containsKey(K key) {
        return cache.containsKey(key);
    }

    public int size() {
        return cache.size();
    }

    // ─── Metrics ─────────────────────────────────────────────────────────────

    public long getHitCount()  { return hitCount.get(); }
    public long getMissCount() { return missCount.get(); }
    public long getEvictions() { return evictions.get(); }

    public double getHitRatio() {
        long total = hitCount.get() + missCount.get();
        return total == 0 ? 0.0 : (double) hitCount.get() / total * 100.0;
    }

    public CacheMetrics getMetrics() {
        return new CacheMetrics(
            hitCount.get(),
            missCount.get(),
            evictions.get(),
            getHitRatio(),
            cache.size(),
            capacity
        );
    }

    public record CacheMetrics(
        long hits,
        long misses,
        long evictions,
        double hitRatioPercent,
        int currentSize,
        int capacity
    ) {}
}
