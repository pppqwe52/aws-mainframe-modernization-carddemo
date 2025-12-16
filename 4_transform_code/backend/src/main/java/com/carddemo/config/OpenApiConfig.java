package com.carddemo.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * OpenApiConfig
 * 
 * SpringDoc OpenAPI 配置類別
 * 
 * 功能：
 * - 配置 API 文件的基本資訊（標題、版本、描述）
 * - 配置 JWT Bearer Token 認證方式
 * - 配置 API 伺服器資訊
 * 
 * 存取方式：
 * - Swagger UI: http://localhost:8080/api/swagger-ui.html
 * - OpenAPI JSON: http://localhost:8080/api/api-docs
 * 
 * Requirements: 2.5
 */
@Configuration
public class OpenApiConfig {
    
    /**
     * 配置 OpenAPI 文件
     * 
     * @return OpenAPI 配置物件
     */
    @Bean
    public OpenAPI cardDemoOpenAPI() {
        return new OpenAPI()
            .info(apiInfo())
            .servers(apiServers())
            .addSecurityItem(securityRequirement())
            .components(new io.swagger.v3.oas.models.Components()
                .addSecuritySchemes("bearerAuth", securityScheme()));
    }
    
    /**
     * API 基本資訊
     */
    private Info apiInfo() {
        return new Info()
            .title("CardDemo API")
            .description("""
                CardDemo 主機應用系統現代化 - 後端 REST API
                
                本 API 提供 CardDemo 系統的核心功能，包括：
                - 使用者認證（登入/登出）
                - 主選單管理
                
                ## 技術棧
                - Java 17
                - Spring Boot 3.2.x
                - Spring Security + JWT
                - PostgreSQL 15
                
                ## 認證方式
                除了登入端點外，所有 API 都需要在 HTTP Header 中提供 JWT Token：
                ```
                Authorization: Bearer <your-jwt-token>
                ```
                
                ## COBOL 程式對應
                - POST /auth/signin → CC00 交易 (COSGN00C)
                - GET /menu/options → CM00 交易 (COMEN01C)
                """)
            .version("1.0.0")
            .contact(new Contact()
                .name("CardDemo Team")
                .email("support@carddemo.com"))
            .license(new License()
                .name("Apache 2.0")
                .url("https://www.apache.org/licenses/LICENSE-2.0.html"));
    }
    
    /**
     * API 伺服器資訊
     */
    private List<Server> apiServers() {
        return List.of(
            new Server()
                .url("http://localhost:8080/api")
                .description("本地開發環境"),
            new Server()
                .url("https://api-dev.carddemo.com/api")
                .description("開發環境"),
            new Server()
                .url("https://api.carddemo.com/api")
                .description("生產環境")
        );
    }
    
    /**
     * 安全需求配置
     */
    private SecurityRequirement securityRequirement() {
        return new SecurityRequirement().addList("bearerAuth");
    }
    
    /**
     * JWT Bearer Token 認證方式配置
     */
    private SecurityScheme securityScheme() {
        return new SecurityScheme()
            .name("bearerAuth")
            .type(SecurityScheme.Type.HTTP)
            .scheme("bearer")
            .bearerFormat("JWT")
            .description("請輸入從登入 API 取得的 JWT Token");
    }
}
