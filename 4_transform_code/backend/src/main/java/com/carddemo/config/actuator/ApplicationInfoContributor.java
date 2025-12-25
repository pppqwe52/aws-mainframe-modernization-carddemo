package com.carddemo.config.actuator;

import org.springframework.boot.actuate.info.Info;
import org.springframework.boot.actuate.info.InfoContributor;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

/**
 * Custom Info Contributor
 * 
 * Provides custom application information for the /actuator/info endpoint
 * Includes application name, version, description, and build information
 * 
 * Requirements: 7.1, 7.3
 */
@Component
public class ApplicationInfoContributor implements InfoContributor {

    @Override
    public void contribute(Info.Builder builder) {
        Map<String, Object> appInfo = new HashMap<>();
        appInfo.put("name", "CardDemo Backend");
        appInfo.put("description", "CardDemo Modernization - Backend Service");
        appInfo.put("version", "1.0.0");
        appInfo.put("timestamp", LocalDateTime.now().format(DateTimeFormatter.ISO_DATE_TIME));
        
        Map<String, Object> buildInfo = new HashMap<>();
        buildInfo.put("java-version", System.getProperty("java.version"));
        buildInfo.put("spring-boot-version", org.springframework.boot.SpringBootVersion.getVersion());
        
        builder.withDetail("application", appInfo);
        builder.withDetail("build", buildInfo);
    }
}
