package com.carddemo.migration;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * COBOL Data Parser
 * 
 * Parses COBOL data formats and converts them to Java types
 * Handles COMP-3 packed decimal, dates, and various COBOL data types
 * 
 * Requirements: 9.1, 9.2
 */
@Slf4j
@Component
public class CobolDataParser {
    
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter TIMESTAMP_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd-HH.mm.ss.SSSSSS");
    
    /**
     * Parse COBOL PIC 9(n) numeric field
     * 
     * @param data Raw string data
     * @param length Expected length
     * @return Parsed long value
     */
    public Long parseNumeric(String data, int length) {
        if (data == null || data.trim().isEmpty()) {
            return null;
        }
        
        try {
            // Remove leading zeros and parse
            String trimmed = data.trim();
            if (trimmed.isEmpty() || trimmed.equals("0")) {
                return 0L;
            }
            return Long.parseLong(trimmed);
        } catch (NumberFormatException e) {
            log.warn("Failed to parse numeric field: {}", data, e);
            return null;
        }
    }
    
    /**
     * Parse COBOL PIC S9(n)V99 signed decimal field
     * Handles COMP-3 packed decimal format with sign indicators
     * 
     * In ASCII files, COMP-3 is represented with special characters:
     * - '{' represents positive zero (0)
     * - '}' represents negative zero (0)
     * - Letters A-I represent positive 1-9
     * - Letters J-R represent negative 1-9
     * 
     * Requirements: 9.2 - COMP-3 packed decimal conversion
     * 
     * @param data Raw string data with COMP-3 encoding
     * @param precision Total digits
     * @param scale Decimal places
     * @return Parsed BigDecimal value
     */
    public BigDecimal parseSignedDecimal(String data, int precision, int scale) {
        if (data == null || data.trim().isEmpty()) {
            return BigDecimal.ZERO;
        }
        
        try {
            String trimmed = data.trim();
            
            // Handle COMP-3 special characters
            char lastChar = trimmed.charAt(trimmed.length() - 1);
            boolean isNegative = false;
            String numericPart = trimmed.substring(0, trimmed.length() - 1);
            
            // Decode the last character (sign indicator)
            int lastDigit = 0;
            if (lastChar == '{' || lastChar == '}') {
                // Zero with sign
                lastDigit = 0;
                isNegative = (lastChar == '}');
            } else if (lastChar >= 'A' && lastChar <= 'I') {
                // Positive 1-9
                lastDigit = lastChar - 'A' + 1;
                isNegative = false;
            } else if (lastChar >= 'J' && lastChar <= 'R') {
                // Negative 1-9
                lastDigit = lastChar - 'J' + 1;
                isNegative = true;
            } else if (Character.isDigit(lastChar)) {
                // Regular digit (positive)
                lastDigit = lastChar - '0';
                isNegative = false;
            } else {
                log.warn("Unknown COMP-3 sign character: {} in data: {}", lastChar, data);
                return BigDecimal.ZERO;
            }
            
            // Reconstruct the number
            String fullNumber = numericPart + lastDigit;
            
            // Remove leading zeros
            fullNumber = fullNumber.replaceFirst("^0+(?!$)", "");
            
            if (fullNumber.isEmpty() || fullNumber.equals("0")) {
                return BigDecimal.ZERO;
            }
            
            // Create BigDecimal with proper scale
            BigDecimal value = new BigDecimal(fullNumber);
            value = value.divide(BigDecimal.TEN.pow(scale), scale, RoundingMode.HALF_UP);
            
            if (isNegative) {
                value = value.negate();
            }
            
            return value;
        } catch (Exception e) {
            log.warn("Failed to parse signed decimal field: {}", data, e);
            return BigDecimal.ZERO;
        }
    }
    
    /**
     * Parse COBOL PIC X(n) alphanumeric field
     * 
     * @param data Raw string data
     * @param length Expected length
     * @return Trimmed string value
     */
    public String parseAlphanumeric(String data, int length) {
        if (data == null) {
            return null;
        }
        
        // Trim trailing spaces
        String trimmed = data.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
    
    /**
     * Parse COBOL date field (format: YYYY-MM-DD)
     * 
     * @param data Raw string data
     * @return Parsed LocalDate
     */
    public LocalDate parseDate(String data) {
        if (data == null || data.trim().isEmpty()) {
            return null;
        }
        
        try {
            return LocalDate.parse(data.trim(), DATE_FORMATTER);
        } catch (DateTimeParseException e) {
            log.warn("Failed to parse date field: {}", data, e);
            return null;
        }
    }
    
    /**
     * Parse COBOL timestamp field (format: YYYY-MM-DD-HH.MM.SS.SSSSSS)
     * 
     * @param data Raw string data
     * @return Parsed LocalDateTime
     */
    public LocalDateTime parseTimestamp(String data) {
        if (data == null || data.trim().isEmpty()) {
            return null;
        }
        
        try {
            return LocalDateTime.parse(data.trim(), TIMESTAMP_FORMATTER);
        } catch (DateTimeParseException e) {
            log.warn("Failed to parse timestamp field: {}", data, e);
            return null;
        }
    }
    
    /**
     * Parse COBOL boolean field (Y/N)
     * 
     * @param data Raw string data
     * @return true if 'Y', false if 'N', null otherwise
     */
    public Boolean parseBoolean(String data) {
        if (data == null || data.trim().isEmpty()) {
            return null;
        }
        
        String trimmed = data.trim().toUpperCase();
        if ("Y".equals(trimmed)) {
            return true;
        } else if ("N".equals(trimmed)) {
            return false;
        }
        
        return null;
    }
    
    /**
     * Extract substring from fixed-width record
     * 
     * @param record Full record string
     * @param start Start position (0-based)
     * @param length Field length
     * @return Extracted substring
     */
    public String extractField(String record, int start, int length) {
        if (record == null || start < 0 || start >= record.length()) {
            return "";
        }
        
        int end = Math.min(start + length, record.length());
        return record.substring(start, end);
    }
}
