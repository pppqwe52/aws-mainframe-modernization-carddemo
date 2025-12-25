package com.carddemo.migration;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * Migration Result DTO
 * Contains summary of migration operation
 */
@Data
@AllArgsConstructor
public class MigrationResult {
    private String migrationName;
    private int totalRecords;
    private int successCount;
    private int failureCount;
    
    public boolean isSuccessful() {
        return failureCount == 0;
    }
    
    public double getSuccessRate() {
        if (totalRecords == 0) {
            return 0.0;
        }
        return (double) successCount / totalRecords * 100.0;
    }
}
