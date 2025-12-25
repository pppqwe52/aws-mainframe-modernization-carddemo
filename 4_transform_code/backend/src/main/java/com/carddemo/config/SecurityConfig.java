package com.carddemo.config;

import com.carddemo.security.JwtAuthenticationFilter;
import com.carddemo.security.RateLimitFilter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

/**
 * Security Configuration
 * 
 * Spring Security configuration class
 * Configures JWT authentication, rate limiting, CORS, endpoint permissions, and other security settings
 * 
 * Corresponds to security validation logic in COBOL programs
 * 
 * Main features:
 * 1. Configure rate limiting filter
 * 2. Configure JWT authentication filter
 * 3. Configure CORS cross-origin settings
 * 4. Configure public endpoints (login)
 * 5. Configure protected endpoints (require authentication)
 * 6. Configure stateless session management
 * 7. Configure BCrypt password encoder with strength 12
 * 
 * Requirements: 1.4, 4.2, 4.3, 5.5
 */
@Slf4j
@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final RateLimitFilter rateLimitFilter;
    private final LoggingFilter loggingFilter;

    /**
     * Configure Security Filter Chain
     * 
     * Defines application security rules and filter chain
     * 
     * @param http HttpSecurity configuration object
     * @return SecurityFilterChain
     * @throws Exception Configuration exception
     * 
     * Requirements: 1.4, 4.2, 4.3, 5.5
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        log.info("Configuring Spring Security Filter Chain");
        
        http
            // Disable CSRF (not needed for JWT Token-based stateless API)
            // Requirement 4.3: Disable CSRF for stateless API
            .csrf(AbstractHttpConfigurer::disable)
            
            // Configure CORS
            // Requirement 5.5: Enable CORS with appropriate origin restrictions
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            
            // Configure endpoint permissions
            .authorizeHttpRequests(auth -> auth
                // Public endpoints - no authentication required
                // Note: context-path is /api, so controller paths don't include /api prefix
                .requestMatchers(HttpMethod.POST, "/v1/auth/signin").permitAll()
                .requestMatchers(HttpMethod.POST, "/v1/auth/signout").permitAll()
                
                // Actuator endpoints - public for container health checks and monitoring
                // Requirement 7.1: Expose health endpoint for container health checks
                // Requirement 7.3: Expose metrics endpoint for Prometheus
                .requestMatchers(HttpMethod.GET, "/actuator/health").permitAll()
                .requestMatchers(HttpMethod.HEAD, "/actuator/health").permitAll()
                .requestMatchers(HttpMethod.GET, "/actuator/health/**").permitAll()
                .requestMatchers(HttpMethod.HEAD, "/actuator/health/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/actuator/info").permitAll()
                .requestMatchers(HttpMethod.GET, "/actuator/metrics").permitAll()
                .requestMatchers(HttpMethod.GET, "/actuator/metrics/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/actuator/prometheus").permitAll()
                
                // OpenAPI documentation endpoints - public in development
                .requestMatchers("/api-docs/**").permitAll()
                .requestMatchers("/swagger-ui/**").permitAll()
                .requestMatchers("/swagger-ui.html").permitAll()
                
                // All other endpoints require authentication
                .anyRequest().authenticated()
            )
            
            // Configure session management - stateless (using JWT)
            .sessionManagement(session -> 
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )
            
            // Add logging filter first (for request tracking)
            // Requirement 7.2: Log all requests with required fields
            .addFilterBefore(loggingFilter, UsernamePasswordAuthenticationFilter.class)
            
            // Add rate limiting filter (before authentication)
            // Requirement 4.2: Implement rate limiting to prevent abuse
            .addFilterBefore(rateLimitFilter, UsernamePasswordAuthenticationFilter.class)
            
            // Add JWT authentication filter
            // Execute before UsernamePasswordAuthenticationFilter
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
        
        log.info("Spring Security configuration complete");
        return http.build();
    }

    /**
     * Configure BCrypt password encoder with strength 12
     * 
     * BCrypt is a secure password hashing algorithm that includes:
     * - Salt generation (prevents rainbow table attacks)
     * - Configurable work factor (strength)
     * - Slow hashing (prevents brute force attacks)
     * 
     * Strength 12 provides good balance between security and performance
     * 
     * @return PasswordEncoder configured with BCrypt strength 12
     * 
     * Requirements: 1.4, 4.3
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        log.info("Configuring password encoder: BCrypt with strength 12");
        return new BCryptPasswordEncoder(12);
    }

    /**
     * Configure CORS (Cross-Origin Resource Sharing)
     * 
     * Allows frontend applications to access backend API from different domains
     * 
     * Configuration items:
     * - Allowed origins
     * - Allowed HTTP methods
     * - Allowed HTTP headers
     * - Whether to allow credentials
     * - Preflight request cache time
     * 
     * @return CorsConfigurationSource
     * 
     * Requirements: 5.5
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        log.info("Configuring CORS settings");
        
        CorsConfiguration configuration = new CorsConfiguration();
        
        // Allowed origins
        // Development: Allow localhost with various ports
        // Production: Should be set to actual frontend domain
        configuration.setAllowedOrigins(Arrays.asList(
            "http://localhost:3000",      // React dev server
            "http://localhost:5173",      // Vite dev server
            "http://localhost:8080",      // Local testing
            "http://localhost:4200"       // Angular dev server (backup)
        ));
        
        // Allowed HTTP methods
        configuration.setAllowedMethods(Arrays.asList(
            "GET", 
            "POST", 
            "PUT", 
            "DELETE", 
            "PATCH", 
            "OPTIONS"
        ));
        
        // Allowed HTTP headers
        configuration.setAllowedHeaders(Arrays.asList(
            "Authorization",              // JWT Token
            "Content-Type",               // Content type
            "Accept",                     // Accept type
            "X-Requested-With",           // AJAX request identifier
            "Cache-Control"               // Cache control
        ));
        
        // Response headers that frontend can read
        configuration.setExposedHeaders(Arrays.asList(
            "Authorization",              // Returned token
            "Content-Disposition"         // File download
        ));
        
        // Allow credentials (Cookies, Authorization Header)
        configuration.setAllowCredentials(true);
        
        // Preflight request cache time (seconds)
        configuration.setMaxAge(3600L);
        
        // Apply to all paths
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        
        log.info("CORS configuration complete: allowedOrigins={}", configuration.getAllowedOrigins());
        return source;
    }
}
