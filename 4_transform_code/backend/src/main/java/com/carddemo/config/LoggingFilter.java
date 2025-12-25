package com.carddemo.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingRequestWrapper;
import org.springframework.web.util.ContentCachingResponseWrapper;

import java.io.IOException;
import java.util.UUID;

/**
 * Filter to add structured logging with MDC (Mapped Diagnostic Context) for request tracking.
 * Logs all HTTP requests with timestamp, user, endpoint, method, status code, and response time.
 */
@Slf4j
@Component
public class LoggingFilter extends OncePerRequestFilter {

    private static final String TRACE_ID = "traceId";
    private static final String USER_ID = "userId";
    private static final String ENDPOINT = "endpoint";
    private static final String METHOD = "method";
    private static final String STATUS_CODE = "statusCode";
    private static final String RESPONSE_TIME = "responseTime";

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        
        // Skip logging for actuator endpoints
        String requestUri = request.getRequestURI();
        if (requestUri.startsWith("/api/actuator")) {
            filterChain.doFilter(request, response);
            return;
        }

        // Generate trace ID
        String traceId = UUID.randomUUID().toString();
        MDC.put(TRACE_ID, traceId);
        
        // Add trace ID to response header for client tracking
        response.setHeader("X-Trace-Id", traceId);

        // Capture request details
        String method = request.getMethod();
        String endpoint = requestUri;
        MDC.put(METHOD, method);
        MDC.put(ENDPOINT, endpoint);

        // Get authenticated user if available
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated() 
                && !"anonymousUser".equals(authentication.getPrincipal())) {
            String userId = authentication.getName();
            MDC.put(USER_ID, userId);
        }

        long startTime = System.currentTimeMillis();

        try {
            // Proceed with the request
            filterChain.doFilter(request, response);
        } finally {
            // Calculate response time
            long responseTime = System.currentTimeMillis() - startTime;
            int statusCode = response.getStatus();
            
            MDC.put(STATUS_CODE, String.valueOf(statusCode));
            MDC.put(RESPONSE_TIME, String.valueOf(responseTime));

            // Log the request
            if (statusCode >= 500) {
                log.error("Request completed with server error: {} {} - Status: {} - Response time: {}ms",
                        method, endpoint, statusCode, responseTime);
            } else if (statusCode >= 400) {
                log.warn("Request completed with client error: {} {} - Status: {} - Response time: {}ms",
                        method, endpoint, statusCode, responseTime);
            } else {
                log.info("Request completed successfully: {} {} - Status: {} - Response time: {}ms",
                        method, endpoint, statusCode, responseTime);
            }

            // Clear MDC to prevent memory leaks
            MDC.clear();
        }
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        // Don't filter static resources
        String path = request.getRequestURI();
        return path.startsWith("/api/swagger-ui") || 
               path.startsWith("/api/api-docs") ||
               path.startsWith("/api/webjars");
    }
}
