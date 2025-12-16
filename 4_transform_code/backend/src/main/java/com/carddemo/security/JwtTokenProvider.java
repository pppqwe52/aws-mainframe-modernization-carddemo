package com.carddemo.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.UnsupportedJwtException;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.SignatureException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * JWT Token Provider
 * 
 * 負責 JWT Token 的產生、驗證和解析
 * 對應 COBOL COMMAREA 的現代化實作
 * 
 * Requirements: 1.6, 2.3, 2.4
 */
@Slf4j
@Component
public class JwtTokenProvider {

    @Value("${jwt.secret}")
    private String jwtSecret;

    @Value("${jwt.expiration}")
    private long jwtExpirationMs;

    /**
     * 產生 JWT Token
     * 
     * 對應 COBOL 程式中設定 COMMAREA 的邏輯
     * 
     * @param userId 使用者ID (對應 CDEMO-USER-ID)
     * @param userType 使用者類型 (對應 CDEMO-USER-TYPE: "A" or "U")
     * @return JWT Token 字串
     * 
     * Requirements: 1.6, 2.3
     */
    public String generateToken(String userId, String userType) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + jwtExpirationMs);

        Map<String, Object> claims = new HashMap<>();
        claims.put("userType", userType);
        claims.put("userId", userId);

        SecretKey key = Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));

        String token = Jwts.builder()
                .subject(userId)
                .claims(claims)
                .issuedAt(now)
                .expiration(expiryDate)
                .signWith(key)
                .compact();

        log.debug("Generated JWT token for user: {} with type: {}", userId, userType);
        return token;
    }

    /**
     * 驗證 JWT Token 的有效性
     * 
     * @param token JWT Token 字串
     * @return true 如果 Token 有效，false 如果無效
     * 
     * Requirements: 2.3
     */
    public boolean validateToken(String token) {
        try {
            SecretKey key = Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
            
            Jwts.parser()
                    .verifyWith(key)
                    .build()
                    .parseSignedClaims(token);
            
            log.debug("JWT token validation successful");
            return true;
            
        } catch (SignatureException ex) {
            log.error("Invalid JWT signature: {}", ex.getMessage());
        } catch (MalformedJwtException ex) {
            log.error("Invalid JWT token: {}", ex.getMessage());
        } catch (ExpiredJwtException ex) {
            log.error("Expired JWT token: {}", ex.getMessage());
        } catch (UnsupportedJwtException ex) {
            log.error("Unsupported JWT token: {}", ex.getMessage());
        } catch (IllegalArgumentException ex) {
            log.error("JWT claims string is empty: {}", ex.getMessage());
        }
        
        return false;
    }

    /**
     * 從 JWT Token 中提取使用者ID
     * 
     * 對應 COBOL 程式中從 COMMAREA 讀取 CDEMO-USER-ID
     * 
     * @param token JWT Token 字串
     * @return 使用者ID
     * 
     * Requirements: 2.3
     */
    public String getUserIdFromToken(String token) {
        SecretKey key = Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
        
        Claims claims = Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
        
        String userId = claims.getSubject();
        log.debug("Extracted userId from token: {}", userId);
        return userId;
    }

    /**
     * 從 JWT Token 中提取使用者類型
     * 
     * 對應 COBOL 程式中從 COMMAREA 讀取 CDEMO-USER-TYPE
     * 
     * @param token JWT Token 字串
     * @return 使用者類型 ("A" or "U")
     * 
     * Requirements: 2.3
     */
    public String getUserTypeFromToken(String token) {
        SecretKey key = Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
        
        Claims claims = Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
        
        String userType = claims.get("userType", String.class);
        log.debug("Extracted userType from token: {}", userType);
        return userType;
    }

    /**
     * 從 JWT Token 中提取所有 Claims
     * 
     * @param token JWT Token 字串
     * @return Claims 物件
     */
    public Claims getAllClaimsFromToken(String token) {
        SecretKey key = Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
        
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    /**
     * 檢查 Token 是否已過期
     * 
     * @param token JWT Token 字串
     * @return true 如果已過期，false 如果未過期
     * 
     * Requirements: 2.4
     */
    public boolean isTokenExpired(String token) {
        try {
            Claims claims = getAllClaimsFromToken(token);
            Date expiration = claims.getExpiration();
            boolean expired = expiration.before(new Date());
            
            if (expired) {
                log.debug("Token has expired at: {}", expiration);
            }
            
            return expired;
        } catch (ExpiredJwtException ex) {
            log.debug("Token is expired");
            return true;
        }
    }

    /**
     * 取得 Token 的過期時間
     * 
     * @param token JWT Token 字串
     * @return 過期時間 Date 物件
     * 
     * Requirements: 2.4
     */
    public Date getExpirationDateFromToken(String token) {
        Claims claims = getAllClaimsFromToken(token);
        Date expiration = claims.getExpiration();
        log.debug("Token expiration date: {}", expiration);
        return expiration;
    }
}
