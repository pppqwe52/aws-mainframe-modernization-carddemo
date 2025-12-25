package com.carddemo.security;

import com.carddemo.config.RateLimitConfig;
import com.carddemo.dto.ApiResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import io.github.bucket4j.Bucket;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import java.io.PrintWriter;
import java.io.StringWriter;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * Rate Limit Filter Test
 * 
 * Tests rate limiting functionality
 * 
 * Requirements: 4.2
 */
@ExtendWith(MockitoExtension.class)
class RateLimitFilterTest {
    
    @Mock
    private HttpServletRequest request;
    
    @Mock
    private HttpServletResponse response;
    
    @Mock
    private FilterChain filterChain;
    
    private RateLimitConfig rateLimitConfig;
    private RateLimitFilter rateLimitFilter;
    private ObjectMapper objectMapper;
    
    @BeforeEach
    void setUp() {
        rateLimitConfig = new RateLimitConfig();
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        rateLimitFilter = new RateLimitFilter(rateLimitConfig, objectMapper);
    }
    
    @Test
    void testRateLimit_AllowsRequestsWithinLimit() throws Exception {
        // Given
        when(request.getRequestURI()).thenReturn("/api/v1/accounts");
        when(request.getMethod()).thenReturn("GET");
        when(request.getRemoteAddr()).thenReturn("127.0.0.1");
        
        // When
        rateLimitFilter.doFilterInternal(request, response, filterChain);
        
        // Then
        verify(filterChain, times(1)).doFilter(request, response);
        verify(response, never()).setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
    }
    
    @Test
    void testRateLimit_BlocksRequestsExceedingLimit() throws Exception {
        // Given
        String clientIp = "127.0.0.1";
        when(request.getRequestURI()).thenReturn("/api/v1/auth/signin");
        when(request.getMethod()).thenReturn("POST");
        when(request.getRemoteAddr()).thenReturn(clientIp);
        
        StringWriter stringWriter = new StringWriter();
        PrintWriter writer = new PrintWriter(stringWriter);
        when(response.getWriter()).thenReturn(writer);
        
        // Exhaust the rate limit (5 requests for auth endpoints)
        Bucket bucket = rateLimitConfig.resolveAuthBucket(clientIp);
        for (int i = 0; i < 5; i++) {
            bucket.tryConsume(1);
        }
        
        // When - Make one more request that should be blocked
        rateLimitFilter.doFilterInternal(request, response, filterChain);
        
        // Then
        verify(filterChain, never()).doFilter(request, response);
        verify(response).setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
        verify(response).addHeader(eq("X-Rate-Limit-Retry-After-Seconds"), anyString());
    }
    
    @Test
    void testRateLimit_SkipsHealthCheckEndpoints() throws Exception {
        // Given
        when(request.getRequestURI()).thenReturn("/health");
        when(request.getMethod()).thenReturn("GET");
        when(request.getRemoteAddr()).thenReturn("127.0.0.1");
        
        // When
        rateLimitFilter.doFilterInternal(request, response, filterChain);
        
        // Then
        verify(filterChain, times(1)).doFilter(request, response);
        verify(response, never()).setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
    }
    
    @Test
    void testRateLimit_UsesXForwardedForHeader() throws Exception {
        // Given
        String forwardedIp = "192.168.1.100";
        when(request.getRequestURI()).thenReturn("/api/v1/accounts");
        when(request.getMethod()).thenReturn("GET");
        when(request.getHeader("X-Forwarded-For")).thenReturn(forwardedIp + ", 10.0.0.1");
        
        // When
        rateLimitFilter.doFilterInternal(request, response, filterChain);
        
        // Then
        verify(filterChain, times(1)).doFilter(request, response);
        // Verify that the bucket was created for the forwarded IP
        assertNotNull(rateLimitConfig.resolveApiBucket(forwardedIp));
    }
    
    @Test
    void testRateLimit_DifferentLimitsForDifferentEndpoints() throws Exception {
        // Given - Auth endpoint has limit of 5
        String clientIp = "127.0.0.1";
        when(request.getRequestURI()).thenReturn("/api/v1/auth/signin");
        when(request.getMethod()).thenReturn("POST");
        when(request.getRemoteAddr()).thenReturn(clientIp);
        
        // Clear cache to start fresh
        rateLimitConfig.clearCache();
        
        // When - Make 5 requests (should all succeed)
        for (int i = 0; i < 5; i++) {
            rateLimitFilter.doFilterInternal(request, response, filterChain);
        }
        
        // Then
        verify(filterChain, times(5)).doFilter(request, response);
        
        // Given - Now test general API endpoint with different IP
        String differentIp = "192.168.1.1";
        when(request.getRequestURI()).thenReturn("/api/v1/accounts");
        when(request.getMethod()).thenReturn("GET");
        when(request.getRemoteAddr()).thenReturn(differentIp);
        
        // When - Make 100 requests (should all succeed as limit is 100)
        for (int i = 0; i < 100; i++) {
            rateLimitFilter.doFilterInternal(request, response, filterChain);
        }
        
        // Then
        verify(filterChain, times(105)).doFilter(request, response); // 5 + 100
    }
}
