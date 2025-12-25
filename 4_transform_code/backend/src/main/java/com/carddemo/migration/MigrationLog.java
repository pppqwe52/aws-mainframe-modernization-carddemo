package com.carddemo.migration;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * Migration Log Entity
 * Tracks data migration operations
 */
@Entity
@Table(name = "migration_log")
@Data
public class MigrationLog {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "migration_name", nullable = false, length = 100)
    private String migrationName;
    
    @Column(name = "source_file", nullable = false)
    private String sourceFile;
    
    @Column(name = "target_table", nullable = false, length = 100)
    private String targetTable;
    
    @Column(name = "records_processed")
    private Integer recordsProcessed = 0;
    
    @Column(name = "records_success")
    private Integer recordsSuccess = 0;
    
    @Column(name = "records_failed")
    private Integer recordsFailed = 0;
    
    @Column(name = "started_at", nullable = false)
    private LocalDateTime startedAt;
    
    @Column(name = "completed_at")
    private LocalDateTime completedAt;
    
    @Column(name = "status", nullable = false, length = 20)
    private String status = "IN_PROGRESS";
    
    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;
}
