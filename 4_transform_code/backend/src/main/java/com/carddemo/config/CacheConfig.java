package com.carddemo.config;

import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.StringRedisSerializer;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

/**
 * Redis Cache Configuration
 * 
 * Configures Redis as the caching provider with custom TTL values for different cache types.
 * Implements requirements 2.2 and 6.2 for caching frequently accessed data.
 */
@Configuration
@EnableCaching
public class CacheConfig {

    // Cache names
    public static final String ACCOUNT_CACHE = "accounts";
    public static final String USER_CACHE = "users";
    public static final String TRANSACTION_SUMMARY_CACHE = "transaction-summaries";
    public static final String CARD_CACHE = "cards";
    public static final String CUSTOMER_CACHE = "customers";

    /**
     * Configure Redis Cache Manager with custom TTL values for different cache types
     * 
     * @param connectionFactory Redis connection factory
     * @return Configured CacheManager
     */
    @Bean
    public CacheManager cacheManager(RedisConnectionFactory connectionFactory) {
        // Default cache configuration
        RedisCacheConfiguration defaultConfig = RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(Duration.ofMinutes(5))  // Default 5-minute TTL
                .serializeKeysWith(
                        RedisSerializationContext.SerializationPair.fromSerializer(new StringRedisSerializer())
                )
                .serializeValuesWith(
                        RedisSerializationContext.SerializationPair.fromSerializer(new GenericJackson2JsonRedisSerializer())
                )
                .disableCachingNullValues();

        // Custom TTL configurations for specific caches
        Map<String, RedisCacheConfiguration> cacheConfigurations = new HashMap<>();
        
        // Account cache: 5-minute TTL (frequently accessed, moderate update frequency)
        cacheConfigurations.put(ACCOUNT_CACHE, defaultConfig.entryTtl(Duration.ofMinutes(5)));
        
        // User cache: 10-minute TTL (rarely changes, frequently accessed)
        cacheConfigurations.put(USER_CACHE, defaultConfig.entryTtl(Duration.ofMinutes(10)));
        
        // Transaction summary cache: 2-minute TTL (frequently updated)
        cacheConfigurations.put(TRANSACTION_SUMMARY_CACHE, defaultConfig.entryTtl(Duration.ofMinutes(2)));
        
        // Card cache: 5-minute TTL (moderate access and update frequency)
        cacheConfigurations.put(CARD_CACHE, defaultConfig.entryTtl(Duration.ofMinutes(5)));
        
        // Customer cache: 10-minute TTL (rarely changes, frequently accessed)
        cacheConfigurations.put(CUSTOMER_CACHE, defaultConfig.entryTtl(Duration.ofMinutes(10)));

        return RedisCacheManager.builder(connectionFactory)
                .cacheDefaults(defaultConfig)
                .withInitialCacheConfigurations(cacheConfigurations)
                .transactionAware()
                .build();
    }
}
