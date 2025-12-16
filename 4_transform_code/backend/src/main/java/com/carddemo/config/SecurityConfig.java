package com.carddemo.config;

import com.carddemo.security.JwtAuthenticationFilter;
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
 * Spring Security 安全配置類別
 * 配置 JWT 認證、CORS、端點權限等安全設定
 * 
 * 對應 COBOL 程式中的安全檢查邏輯
 * 
 * 主要功能：
 * 1. 配置 JWT 認證過濾器
 * 2. 配置 CORS 跨域設定
 * 3. 配置公開端點（登入）
 * 4. 配置受保護端點（需要認證）
 * 5. 配置無狀態 Session 管理
 * 
 * Requirements: 1.6, 7.7, 7.8
 */
@Slf4j
@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    /**
     * 配置 Security Filter Chain
     * 
     * 定義應用程式的安全規則和過濾器鏈
     * 
     * @param http HttpSecurity 配置物件
     * @return SecurityFilterChain
     * @throws Exception 配置例外
     * 
     * Requirements: 1.6, 7.7, 7.8
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        log.info("配置 Spring Security Filter Chain");
        
        http
            // 禁用 CSRF（因為使用 JWT Token，不需要 CSRF 保護）
            .csrf(AbstractHttpConfigurer::disable)
            
            // 配置 CORS
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            
            // 配置端點權限
            .authorizeHttpRequests(auth -> auth
                // 公開端點 - 不需要認證
                .requestMatchers(HttpMethod.POST, "/auth/signin").permitAll()
                .requestMatchers(HttpMethod.GET, "/actuator/health").permitAll()
                .requestMatchers(HttpMethod.GET, "/actuator/info").permitAll()
                
                // OpenAPI 文件端點 - 開發環境公開
                .requestMatchers("/api-docs/**").permitAll()
                .requestMatchers("/swagger-ui/**").permitAll()
                .requestMatchers("/swagger-ui.html").permitAll()
                
                // 所有其他端點都需要認證
                .anyRequest().authenticated()
            )
            
            // 配置 Session 管理 - 無狀態（使用 JWT）
            .sessionManagement(session -> 
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )
            
            // 加入 JWT 認證過濾器
            // 在 UsernamePasswordAuthenticationFilter 之前執行
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
        
        log.info("Spring Security 配置完成");
        return http.build();
    }

    /**
     * 配置 CORS（跨域資源共享）
     * 
     * 允許前端應用程式從不同的域名存取後端 API
     * 
     * 配置項目：
     * - 允許的來源（Origin）
     * - 允許的 HTTP 方法
     * - 允許的 HTTP Header
     * - 是否允許攜帶憑證（Credentials）
     * - 預檢請求的快取時間
     * 
     * @return CorsConfigurationSource
     * 
     * Requirements: 7.7, 7.8
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        log.info("配置 CORS 設定");
        
        CorsConfiguration configuration = new CorsConfiguration();
        
        // 允許的來源
        // 開發環境：允許 localhost 的各種埠號
        // 生產環境：應該設定為實際的前端域名
        configuration.setAllowedOrigins(Arrays.asList(
            "http://localhost:3000",      // React 開發伺服器
            "http://localhost:5173",      // Vite 開發伺服器
            "http://localhost:8080",      // 本地測試
            "http://localhost:4200"       // Angular 開發伺服器（備用）
        ));
        
        // 允許的 HTTP 方法
        configuration.setAllowedMethods(Arrays.asList(
            "GET", 
            "POST", 
            "PUT", 
            "DELETE", 
            "PATCH", 
            "OPTIONS"
        ));
        
        // 允許的 HTTP Header
        configuration.setAllowedHeaders(Arrays.asList(
            "Authorization",              // JWT Token
            "Content-Type",               // 內容類型
            "Accept",                     // 接受類型
            "X-Requested-With",           // AJAX 請求標識
            "Cache-Control"               // 快取控制
        ));
        
        // 允許前端讀取的 Response Header
        configuration.setExposedHeaders(Arrays.asList(
            "Authorization",              // 回傳的 Token
            "Content-Disposition"         // 檔案下載
        ));
        
        // 允許攜帶憑證（Cookies、Authorization Header）
        configuration.setAllowCredentials(true);
        
        // 預檢請求的快取時間（秒）
        configuration.setMaxAge(3600L);
        
        // 套用到所有路徑
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        
        log.info("CORS 配置完成: allowedOrigins={}", configuration.getAllowedOrigins());
        return source;
    }

    /**
     * 配置密碼編碼器（未來擴展）
     * 
     * 目前 COBOL 程式使用明文密碼
     * 未來可以加入密碼加密功能
     * 
     * 注意：此方法目前被註解，因為原始 COBOL 程式使用明文密碼比對
     * 如果要啟用密碼加密，需要：
     * 1. 取消此方法的註解
     * 2. 在 AuthenticationService 中使用 passwordEncoder.matches()
     * 3. 遷移現有密碼資料
     */
    /*
    @Bean
    public PasswordEncoder passwordEncoder() {
        log.info("配置密碼編碼器: BCrypt");
        return new BCryptPasswordEncoder();
    }
    */
}
