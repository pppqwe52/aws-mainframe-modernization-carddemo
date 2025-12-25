package com.carddemo.repository;

import com.carddemo.migration.MigrationError;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Migration Error Repository
 */
@Repository
public interface MigrationErrorRepository extends JpaRepository<MigrationError, Long> {
    
    List<MigrationError> findByMigrationLogId(Long migrationLogId);
}
