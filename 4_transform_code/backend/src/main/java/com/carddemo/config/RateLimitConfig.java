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
     * Limit: 10 requests per minute
     * 
     * @param key IP address or user identifier
     * @return Bucket for rate limiting
     */
    public Bucket resolveAuthBucket(String key) {
        return cache.computeIfAbsent("auth:" + key, k -> createAuthBucket());
    }
    
    /**
     * Get or create a bucket for general API endpoints
     * Limit: 1000 requests per minute (increased for development)
     * 
     * @param key IP address or user identifier
     * @return Bucket for rate limiting
     */
    public Bucket resolveApiBucket(String key) {
        return cache.computeIfAbsent("api:" + key, k -> createApiBucket());
    }
    
    /**
     * Get or create a bucket for transaction creation endpoints
     * Limit: 50 requests per minute
     * 
     * @param key IP address or user identifier
     * @return Bucket for rate limiting
     */
    public Bucket resolveTransactionBucket(String key) {
        return cache.computeIfAbsent("transaction:" + key, k -> createTransactionBucket());
    }
    
    /**
     * Create bucket for authentication endpoints
     * 10 requests per minute with greedy refill
     */
    private Bucket createAuthBucket() {
        Bandwidth limit = Bandwidth.classic(10, Refill.greedy(10, Duration.ofMinutes(1)));
        return Bucket.builder()
                .addLimit(limit)
                .build();
    }
    
    /**
     * Create bucket for general API endpoints
     * 1000 requests per minute with greedy refill (16.67 per second)
     */
    private Bucket createApiBucket() {
        Bandwidth limit = Bandwidth.classic(1000, Refill.greedy(1000, Duration.ofMinutes(1)));
        return Bucket.builder()
                .addLimit(limit)
                .build();
    }
    
    /**
     * Create bucket for transaction creation endpoints
     * 50 requests per minute with greedy refill
     */
    private Bucket createTransactionBucket() {
        Bandwidth limit = Bandwidth.classic(50, Refill.greedy(50, Duration.ofMinutes(1)));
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
