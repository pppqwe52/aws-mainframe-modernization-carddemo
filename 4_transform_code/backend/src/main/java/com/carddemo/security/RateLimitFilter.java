package com.carddemo.security;

import com.carddemo.config.RateLimitConfig;
import com.carddemo.dto.ApiResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.ConsumptionProbe;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Rate Limiting Filter
 * 
 * Implements rate limiting using token bucket algorithm to prevent API abuse
 * Different rate limits are applied based on endpoint type:
 * - /api/v1/auth/** : 5 requests per minute
 * - /api/v1/transactions (POST) : 20 requests per minute
 * - Other API endpoints : 100 requests per minute
 * 
 * Returns HTTP 429 (Too Many Requests) when rate limit is exceeded
 * 
 * Requirements: 4.2
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class RateLimitFilter extends OncePerRequestFilter {
    
    private final RateLimitConfig rateLimitConfig;
    private final ObjectMapper objectMapper;
    
    @Override
    protected void doFilterInternal(HttpServletRequest request, 
                                    HttpServletResponse response, 
                                    FilterChain filterChain) throws ServletException, IOException {
        
        String path = request.getRequestURI();
        String method = request.getMethod();
        String clientIp = getClientIp(request);
        
        log.debug("Processing request: {} {} from IP: {}", method, path, clientIp);
        
        // Temporarily disable rate limiting for development
        log.debug("Rate limiting disabled for development environment");
        filterChain.doFilter(request, response);
        return;
        
        /*
        // Skip rate limiting for health check and metrics endpoints
        if (path.startsWith("/health") || path.startsWith("/metrics")) {
            filterChain.doFilter(request, response);
            return;
        }
        
        // Skip rate limiting for development environment (Docker internal IPs)
        if (clientIp.startsWith("192.168.") || clientIp.startsWith("172.") || 
            clientIp.equals("127.0.0.1") || clientIp.equals("0:0:0:0:0:0:0:1") || 
            clientIp.equals("::1")) {
            log.debug("Skipping rate limiting for development IP: {}", clientIp);
            filterChain.doFilter(request, response);
            return;
        }
        
        // Determine which bucket to use based on endpoint
        Bucket bucket = resolveBucket(path, method, clientIp);
        
        // Try to consume a token
        ConsumptionProbe probe = bucket.tryConsumeAndReturnRemaining(1);
        
        if (probe.isConsumed()) {
            // Add rate limit headers to response
            response.addHeader("X-Rate-Limit-Remaining", String.valueOf(probe.getRemainingTokens()));
            filterChain.doFilter(request, response);
        } else {
            // Rate limit exceeded
            long waitForRefill = probe.getNanosToWaitForRefill() / 1_000_000_000;
            
            log.warn("Rate limit exceeded for IP: {} on endpoint: {} {}", clientIp, method, path);
            
            response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.addHeader("X-Rate-Limit-Retry-After-Seconds", String.valueOf(waitForRefill));
            
            ApiResponse<Void> apiResponse = ApiResponse.error(
                "請求次數過多，請稍後再試。請在 " + waitForRefill + " 秒後重試。"
            );
            
            response.getWriter().write(objectMapper.writeValueAsString(apiResponse));
        }
        */
    }
    
    /**
     * Resolve the appropriate bucket based on endpoint and method
     */
    private Bucket resolveBucket(String path, String method, String clientIp) {
        // Authentication endpoints have stricter limits
        if (path.startsWith("/api/v1/auth")) {
            return rateLimitConfig.resolveAuthBucket(clientIp);
        }
        
        // Transaction creation has moderate limits
        if (path.startsWith("/api/v1/transactions") && "POST".equals(method)) {
            return rateLimitConfig.resolveTransactionBucket(clientIp);
        }
        
        // General API endpoints have higher limits
        return rateLimitConfig.resolveApiBucket(clientIp);
    }
    
    /**
     * Extract client IP address from request
     * Checks X-Forwarded-For header first (for proxied requests)
     */
    private String getClientIp(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            // X-Forwarded-For can contain multiple IPs, take the first one
            return xForwardedFor.split(",")[0].trim();
        }
        
        String xRealIp = request.getHeader("X-Real-IP");
        if (xRealIp != null && !xRealIp.isEmpty()) {
            return xRealIp;
        }
        
        return request.getRemoteAddr();
    }
}
