package com.carddemo.testdata;

import com.carddemo.entity.UserSecurity;
import com.carddemo.repository.UserSecurityRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Test Data Builder for Login Verification Tests
 * 
 * Provides utility methods to create test users for BDD scenarios
 * Corresponds to COBOL USRSEC file test data setup
 */
@Component
@RequiredArgsConstructor
public class LoginTestDataBuilder {

    private final UserSecurityRepository userSecurityRepository;
    private final PasswordEncoder passwordEncoder;

    /**
     * Create admin user for testing
     * Corresponds to COBOL SEC-USR-TYPE = 'A'
     */
    public UserSecurity createAdminUser(String userId, String password) {
        return createUser(userId, password, UserSecurity.UserType.A, "Admin", "User");
    }

    /**
     * Create regular user for testing
     * Corresponds to COBOL SEC-USR-TYPE = 'U'
     */
    public UserSecurity createRegularUser(String userId, String password) {
        return createUser(userId, password, UserSecurity.UserType.U, "Regular", "User");
    }

    /**
     * Create legacy user with plaintext password
     * Simulates COBOL system before BCrypt migration
     */
    public UserSecurity createLegacyUser(String userId, String plaintextPassword) {
        UserSecurity user = UserSecurity.builder()
            .secUsrId(userId)
            .secUsrFname("Legacy")
            .secUsrLname("User")
            .secUsrPwd(plaintextPassword)  // Store as plaintext (legacy format)
            .secUsrType(UserSecurity.UserType.U)
            .build();
        
        return userSecurityRepository.save(user);
    }

    /**
     * Create user with custom attributes
     */
    public UserSecurity createUser(String userId, String password, UserSecurity.UserType userType, 
                                  String firstName, String lastName) {
        UserSecurity user = UserSecurity.builder()
            .secUsrId(userId)
            .secUsrFname(firstName)
            .secUsrLname(lastName)
            .secUsrPwd(passwordEncoder.encode(password))
            .secUsrType(userType)
            .build();
        
        return userSecurityRepository.save(user);
    }

    /**
     * Create standard test dataset
     * Provides common users for multiple test scenarios
     */
    public void createStandardTestDataset() {
        // Admin users
        createAdminUser("ADMIN001", "ADMIN123");
        createAdminUser("SYSADMIN", "SYS12345");
        
        // Regular users
        createRegularUser("USER0001", "USER1234");
        createRegularUser("TESTUSER", "TEST5678");
        createRegularUser("DEMOUSER", "DEMO9999");
        
        // Legacy users (for migration testing)
        createLegacyUser("LEGACY01", "LEGACY99");
        createLegacyUser("OLDUSER1", "OLDPASS1");
        
        // Boundary condition users
        createUser("MAXLNGTH", "MAXPASS1", UserSecurity.UserType.U, "Max", "Length");
        createUser("A", "B", UserSecurity.UserType.U, "Min", "Length");
        
        // Case testing users
        createUser("CASETEST", "TESTPASS", UserSecurity.UserType.U, "Case", "Test");
    }

    /**
     * Clear all test data
     */
    public void clearTestData() {
        userSecurityRepository.deleteAll();
    }

    /**
     * Verify user exists with expected attributes
     */
    public boolean verifyUser(String userId, UserSecurity.UserType expectedType) {
        return userSecurityRepository.findBySecUsrId(userId)
            .map(user -> user.getSecUsrType() == expectedType)
            .orElse(false);
    }

    /**
     * Check if password is in BCrypt format
     */
    public boolean isBcryptPassword(String userId) {
        return userSecurityRepository.findBySecUsrId(userId)
            .map(user -> user.getSecUsrPwd().startsWith("$2a$") || 
                        user.getSecUsrPwd().startsWith("$2b$") || 
                        user.getSecUsrPwd().startsWith("$2y$"))
            .orElse(false);
    }

    /**
     * Check if password is in legacy plaintext format
     */
    public boolean isLegacyPassword(String userId) {
        return userSecurityRepository.findBySecUsrId(userId)
            .map(user -> !user.getSecUsrPwd().startsWith("$2"))
            .orElse(false);
    }
}
