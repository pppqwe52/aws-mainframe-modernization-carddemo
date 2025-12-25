package com.carddemo.config;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.Refill;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Rate Limiting Configuration
 * 
 * Configures rate limits for different API endpoints to prevent abuse
 * Uses Bucket4j token bucket algorithm
 * 
 * Rate Limits:
 * - Authentication endpoints: 5 requests per minute
 * - General API endpoints: 100 requests per minute
 * - Transaction creation: 20 requests per minute
 * 
 * Requirements: 4.2
 */
@Configuration
public class RateLimitConfig {
    
    /**
     * Cache for storing rate limit buckets per IP address
     */
    private final Map<String, Bucket> cache = new ConcurrentHashMap<>();
    
    /**
     * Get or create a bucket for authentication endpoints
     * Limit: 5 requests per minute
     * 
     * @param key IP address or user identifier
     * @return Bucket for rate limiting
     */
    public Bucket resolveAuthBucket(String key) {
        return cache.computeIfAbsent(key, k -> createAuthBucket());
    }
    
    /**
     * Get or create a bucket for general API endpoints
     * Limit: 100 requests per minute
     * 
     * @param key IP address or user identifier
     * @return Bucket for rate limiting
     */
    public Bucket resolveApiBucket(String key) {
        return cache.computeIfAbsent(key, k -> createApiBucket());
    }
    
    /**
     * Get or create a bucket for transaction creation endpoints
     * Limit: 20 requests per minute
     * 
     * @param key IP address or user identifier
     * @return Bucket for rate limiting
     */
    public Bucket resolveTransactionBucket(String key) {
        return cache.computeIfAbsent(key, k -> createTransactionBucket());
    }
    
    /**
     * Create bucket for authentication endpoints
     * 5 requests per minute with greedy refill
     */
    private Bucket createAuthBucket() {
        Bandwidth limit = Bandwidth.classic(5, Refill.greedy(5, Duration.ofMinutes(1)));
        return Bucket.builder()
                .addLimit(limit)
                .build();
    }
    
    /**
     * Create bucket for general API endpoints
     * 100 requests per minute with greedy refill
     */
    private Bucket createApiBucket() {
        Bandwidth limit = Bandwidth.classic(100, Refill.greedy(100, Duration.ofMinutes(1)));
        return Bucket.builder()
                .addLimit(limit)
                .build();
    }
    
    /**
     * Create bucket for transaction creation endpoints
     * 20 requests per minute with greedy refill
     */
    private Bucket createTransactionBucket() {
        Bandwidth limit = Bandwidth.classic(20, Refill.greedy(20, Duration.ofMinutes(1)));
        return Bucket.builder()
                .addLimit(limit)
                .build();
    }
    
    /**
     * Clear the cache (useful for testing)
     */
    public void clearCache() {
        cache.clear();
    }
}
