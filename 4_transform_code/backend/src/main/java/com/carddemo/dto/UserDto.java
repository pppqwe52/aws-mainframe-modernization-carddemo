package com.carddemo.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * UserDto
 * 
 * User Data Transfer Object for returning user information
 * Used for getCurrentUser endpoint
 * 
 * Requirements: 1.1, 1.2
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserDto {
    
    /**
     * User ID
     * 
     * Corresponds to COBOL: SEC-USR-ID
     */
    private String userId;
    
    /**
     * First name
     * 
     * Corresponds to COBOL: SEC-USR-FNAME
     */
    private String firstName;
    
    /**
     * Last name
     * 
     * Corresponds to COBOL: SEC-USR-LNAME
     */
    private String lastName;
    
    /**
     * User type
     * 
     * Corresponds to COBOL: SEC-USR-TYPE
     * Possible values:
     * - "A" = Admin
     * - "U" = User
     */
    private String userType;
    
    /**
     * Full name (computed)
     * 
     * @return First name + Last name
     */
    @JsonIgnore
    public String getFullName() {
        if (lastName != null && !lastName.trim().isEmpty()) {
            return firstName + " " + lastName;
        }
        return firstName;
    }
}
