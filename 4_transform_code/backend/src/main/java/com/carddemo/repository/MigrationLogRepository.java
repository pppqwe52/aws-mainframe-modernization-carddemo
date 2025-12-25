package com.carddemo.repository;

import com.carddemo.migration.MigrationLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Migration Log Repository
 */
@Repository
public interface MigrationLogRepository extends JpaRepository<MigrationLog, Long> {
    
    List<MigrationLog> findByStatus(String status);
    
    List<MigrationLog> findByTargetTable(String targetTable);
}
