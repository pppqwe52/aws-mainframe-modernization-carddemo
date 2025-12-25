package com.carddemo.repository;

import com.carddemo.entity.UserSecurity;
import com.carddemo.entity.UserSecurity.UserType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * UserSecurityRepository
 * 
 * Spring Data JPA Repository for UserSecurity entity
 * Provides database access methods for user security data
 * 
 * Corresponds to USRSEC file operations in COBOL programs:
 * - READ FILE('USRSEC') INTO(SEC-USER-DATA)
 * - STARTBR FILE('USRSEC')
 * 
 * Requirements: 1.1
 */
@Repository
public interface UserSecurityRepository extends JpaRepository<UserSecurity, String> {
    
    /**
     * Find user by user ID
     * 
     * Corresponds to COBOL login validation logic:
     * READ FILE('USRSEC') INTO(SEC-USER-DATA)
     * 
     * Used for user login validation. Password verification is done
     * in the service layer using BCrypt.
     * 
     * @param secUsrId User ID (max 8 characters)
     * @return Optional containing UserSecurity if found, empty otherwise
     * 
     * Requirements: 1.1 - Backend queries user data
     */
    Optional<UserSecurity> findBySecUsrId(String secUsrId);
    
    /**
     * Check if user ID exists
     * 
     * Used to verify if a user exists in the system without password verification.
     * Can be used to check if user ID is already taken during registration,
     * or to provide more precise error messages during login.
     * 
     * @param secUsrId User ID (max 8 characters)
     * @return true if user exists, false otherwise
     * 
     * Requirements: 1.1 - Backend queries user data
     */
    boolean existsBySecUsrId(String secUsrId);
    
    /**
     * Find all users by user type, ordered by user ID
     * 
     * Corresponds to user list query in COBOL programs:
     * STARTBR FILE('USRSEC') RIDFLD(SEC-USR-TYPE)
     * 
     * Used for administrative functions, such as:
     * - List all administrators
     * - List all regular users
     * - User management reports
     * 
     * @param secUsrType User type (A=Admin, U=User)
     * @return List of UserSecurity ordered by user ID
     * 
     * Requirements: 1.1 - Backend queries user data
     */
    List<UserSecurity> findBySecUsrTypeOrderBySecUsrId(UserType secUsrType);
}
