package com.carddemo.migration;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * Migration Error Entity
 * Stores detailed error information for failed migration records
 */
@Entity
@Table(name = "migration_errors")
@Data
public class MigrationError {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "migration_log_id", nullable = false)
    private Long migrationLogId;
    
    @Column(name = "record_number", nullable = false)
    private Integer recordNumber;
    
    @Column(name = "source_data", columnDefinition = "TEXT")
    private String sourceData;
    
    @Column(name = "error_type", nullable = false, length = 50)
    private String errorType;
    
    @Column(name = "error_message", nullable = false, columnDefinition = "TEXT")
    private String errorMessage;
    
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();
}
