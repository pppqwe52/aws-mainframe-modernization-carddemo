package com.carddemo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * Data Transfer Object for Customer
 * Implements Serializable for Redis caching
 * 
 * Requirements: 2.1, 4.5
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Customer information")
public class CustomerDto implements Serializable {
    private static final long serialVersionUID = 1L;
    
    @NotBlank(message = "Customer ID is required")
    @Size(max = 9, message = "Customer ID must be at most 9 characters")
    @Pattern(regexp = "^[0-9]{9}$", message = "Customer ID must be 9 digits")
    @Schema(description = "Customer ID", example = "000000001", required = true)
    private String custId;
    
    @NotBlank(message = "First name is required")
    @Size(max = 25, message = "First name must be at most 25 characters")
    @Schema(description = "Customer first name", example = "John", required = true)
    private String custFirstName;
    
    @Size(max = 25, message = "Middle name must be at most 25 characters")
    @Schema(description = "Customer middle name", example = "M")
    private String custMiddleName;
    
    @NotBlank(message = "Last name is required")
    @Size(max = 25, message = "Last name must be at most 25 characters")
    @Schema(description = "Customer last name", example = "Doe", required = true)
    private String custLastName;
    
    @Size(max = 50, message = "Address line 1 must be at most 50 characters")
    @Schema(description = "Address line 1", example = "123 Main St")
    private String custAddrLine1;
    
    @Size(max = 50, message = "Address line 2 must be at most 50 characters")
    @Schema(description = "Address line 2", example = "Apt 4B")
    private String custAddrLine2;
    
    @Size(max = 50, message = "Address line 3 must be at most 50 characters")
    @Schema(description = "Address line 3")
    private String custAddrLine3;
    
    @Size(max = 2, message = "State code must be at most 2 characters")
    @Pattern(regexp = "^[A-Z]{2}$", message = "State code must be 2 uppercase letters", groups = StateValidation.class)
    @Schema(description = "State code", example = "NY")
    private String custAddrStateCd;
    
    @Size(max = 3, message = "Country code must be at most 3 characters")
    @Pattern(regexp = "^[A-Z]{3}$", message = "Country code must be 3 uppercase letters", groups = CountryValidation.class)
    @Schema(description = "Country code", example = "USA")
    private String custAddrCountryCd;
    
    @Size(max = 10, message = "ZIP code must be at most 10 characters")
    @Pattern(regexp = "^[0-9]{5}(-[0-9]{4})?$", message = "ZIP code must be in format 12345 or 12345-6789", groups = ZipValidation.class)
    @Schema(description = "ZIP code", example = "10001")
    private String custAddrZip;
    
    @Size(max = 15, message = "Phone number 1 must be at most 15 characters")
    @Pattern(regexp = "^[0-9\\-\\+\\(\\)\\s]*$", message = "Phone number contains invalid characters", groups = PhoneValidation.class)
    @Schema(description = "Primary phone number", example = "+1-555-123-4567")
    private String custPhoneNum1;
    
    @Size(max = 15, message = "Phone number 2 must be at most 15 characters")
    @Pattern(regexp = "^[0-9\\-\\+\\(\\)\\s]*$", message = "Phone number contains invalid characters", groups = PhoneValidation.class)
    @Schema(description = "Secondary phone number", example = "+1-555-987-6543")
    private String custPhoneNum2;
    
    @Size(max = 9, message = "SSN must be at most 9 characters")
    @Pattern(regexp = "^[0-9]{9}$", message = "SSN must be 9 digits", groups = SsnValidation.class)
    @Schema(description = "Social Security Number", example = "123456789")
    private String custSsn;
    
    @Size(max = 20, message = "Government issued ID must be at most 20 characters")
    @Schema(description = "Government issued ID", example = "DL123456789")
    private String custGovtIssuedId;
    
    @Past(message = "Date of birth must be in the past")
    @Schema(description = "Date of birth", example = "1990-01-15")
    private LocalDate custDobYyyyMmDd;
    
    @Min(value = 300, message = "FICO credit score must be at least 300")
    @Max(value = 850, message = "FICO credit score must be at most 850")
    @Schema(description = "FICO credit score", example = "720")
    private Integer custFicoCreditScore;
    
    /**
     * Validation groups for optional pattern validations
     */
    public interface StateValidation {}
    public interface CountryValidation {}
    public interface ZipValidation {}
    public interface PhoneValidation {}
    public interface SsnValidation {}
}
