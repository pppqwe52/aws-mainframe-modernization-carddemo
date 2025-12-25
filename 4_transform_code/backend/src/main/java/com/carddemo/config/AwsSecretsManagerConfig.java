package com.carddemo.config;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.secretsmanager.SecretsManagerClient;
import software.amazon.awssdk.services.secretsmanager.model.GetSecretValueRequest;
import software.amazon.awssdk.services.secretsmanager.model.GetSecretValueResponse;
import software.amazon.awssdk.services.secretsmanager.model.SecretsManagerException;

import java.util.HashMap;
import java.util.Map;

/**
 * AWS Secrets Manager Configuration
 * 
 * Retrieves sensitive configuration from AWS Secrets Manager on application startup.
 * This ensures that database credentials, JWT secrets, and other sensitive data
 * are not stored in plaintext configuration files.
 * 
 * Requirements: 12.3
 */
@Slf4j
@Configuration
@ConditionalOnProperty(name = "aws.secrets.enabled", havingValue = "true", matchIfMissing = false)
public class AwsSecretsManagerConfig {

    @Value("${aws.secrets.region:us-east-1}")
    private String awsRegion;

    @Value("${aws.secrets.database.name:carddemo/database}")
    private String databaseSecretName;

    @Value("${aws.secrets.jwt.name:carddemo/jwt}")
    private String jwtSecretName;

    private SecretsManagerClient secretsManagerClient;
    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * Initialize AWS Secrets Manager client
     */
    @PostConstruct
    public void init() {
        log.info("Initializing AWS Secrets Manager client for region: {}", awsRegion);
        
        try {
            this.secretsManagerClient = SecretsManagerClient.builder()
                    .region(Region.of(awsRegion))
                    .credentialsProvider(DefaultCredentialsProvider.create())
                    .build();
            
            log.info("AWS Secrets Manager client initialized successfully");
        } catch (Exception e) {
            log.error("Failed to initialize AWS Secrets Manager client", e);
            throw new RuntimeException("Failed to initialize AWS Secrets Manager", e);
        }
    }

    /**
     * Retrieve database credentials from AWS Secrets Manager
     * 
     * Expected secret format (JSON):
     * {
     *   "username": "carddemo",
     *   "password": "secure-password",
     *   "host": "database-host.rds.amazonaws.com",
     *   "port": 5432,
     *   "database": "carddemo"
     * }
     * 
     * @return Map containing database credentials
     * Requirements: 12.3
     */
    @Bean(name = "databaseCredentials")
    public Map<String, String> getDatabaseCredentials() {
        log.info("Retrieving database credentials from AWS Secrets Manager: {}", databaseSecretName);
        
        try {
            String secretString = getSecretValue(databaseSecretName);
            JsonNode secretJson = objectMapper.readTree(secretString);
            
            Map<String, String> credentials = new HashMap<>();
            credentials.put("username", secretJson.get("username").asText());
            credentials.put("password", secretJson.get("password").asText());
            credentials.put("host", secretJson.get("host").asText());
            credentials.put("port", secretJson.get("port").asText());
            credentials.put("database", secretJson.get("database").asText());
            
            // Construct JDBC URL
            String jdbcUrl = String.format("jdbc:postgresql://%s:%s/%s",
                    credentials.get("host"),
                    credentials.get("port"),
                    credentials.get("database"));
            credentials.put("url", jdbcUrl);
            
            log.info("Database credentials retrieved successfully from Secrets Manager");
            log.debug("Database host: {}, port: {}, database: {}", 
                    credentials.get("host"), 
                    credentials.get("port"), 
                    credentials.get("database"));
            
            // Set system properties for Spring to use
            System.setProperty("spring.datasource.url", jdbcUrl);
            System.setProperty("spring.datasource.username", credentials.get("username"));
            System.setProperty("spring.datasource.password", credentials.get("password"));
            
            return credentials;
            
        } catch (Exception e) {
            log.error("Failed to retrieve database credentials from Secrets Manager", e);
            throw new RuntimeException("Failed to retrieve database credentials", e);
        }
    }

    /**
     * Retrieve JWT secret from AWS Secrets Manager
     * 
     * Expected secret format (JSON):
     * {
     *   "secret": "your-jwt-secret-key-here"
     * }
     * 
     * @return JWT secret string
     * Requirements: 12.3
     */
    @Bean(name = "jwtSecretFromAws")
    public String getJwtSecret() {
        log.info("Retrieving JWT secret from AWS Secrets Manager: {}", jwtSecretName);
        
        try {
            String secretString = getSecretValue(jwtSecretName);
            JsonNode secretJson = objectMapper.readTree(secretString);
            
            String jwtSecret = secretJson.get("secret").asText();
            
            log.info("JWT secret retrieved successfully from Secrets Manager");
            
            // Set system property for Spring to use
            System.setProperty("jwt.secret", jwtSecret);
            
            return jwtSecret;
            
        } catch (Exception e) {
            log.error("Failed to retrieve JWT secret from Secrets Manager", e);
            throw new RuntimeException("Failed to retrieve JWT secret", e);
        }
    }

    /**
     * Retrieve secret value from AWS Secrets Manager
     * 
     * @param secretName Name of the secret to retrieve
     * @return Secret value as string
     */
    private String getSecretValue(String secretName) {
        try {
            GetSecretValueRequest getSecretValueRequest = GetSecretValueRequest.builder()
                    .secretId(secretName)
                    .build();

            GetSecretValueResponse getSecretValueResponse = 
                    secretsManagerClient.getSecretValue(getSecretValueRequest);

            String secret = getSecretValueResponse.secretString();
            
            if (secret == null || secret.isEmpty()) {
                throw new RuntimeException("Secret value is empty for: " + secretName);
            }
            
            return secret;
            
        } catch (SecretsManagerException e) {
            log.error("Failed to retrieve secret: {} - Error: {}", secretName, e.getMessage());
            throw new RuntimeException("Failed to retrieve secret: " + secretName, e);
        }
    }

    /**
     * Close Secrets Manager client on shutdown
     */
    public void destroy() {
        if (secretsManagerClient != null) {
            log.info("Closing AWS Secrets Manager client");
            secretsManagerClient.close();
        }
    }
}
