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
 * Data Transfer Object for Card
 * Implements Serializable for Redis caching
 * 
 * Requirements: 2.1, 4.5
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Card information")
public class CardDto implements Serializable {
    private static final long serialVersionUID = 1L;
    
    @NotBlank(message = "Card number is required")
    @Size(min = 16, max = 16, message = "Card number must be exactly 16 characters")
    @Pattern(regexp = "^[0-9]{16}$", message = "Card number must be 16 digits")
    @Schema(description = "Card number", example = "4000123456789010", required = true)
    private String cardNum;
    
    @NotBlank(message = "Account ID is required")
    @Size(max = 11, message = "Account ID must be at most 11 characters")
    @Pattern(regexp = "^[0-9]{11}$", message = "Account ID must be 11 digits")
    @Schema(description = "Account ID", example = "00000000001", required = true)
    private String cardAcctId;
    
    @NotBlank(message = "CVV code is required")
    @Size(min = 3, max = 3, message = "CVV code must be exactly 3 characters")
    @Pattern(regexp = "^[0-9]{3}$", message = "CVV code must be 3 digits")
    @Schema(description = "CVV code", example = "123", required = true)
    private String cardCvvCd;
    
    @NotBlank(message = "Embossed name is required")
    @Size(max = 50, message = "Embossed name must be at most 50 characters")
    @Schema(description = "Embossed name on card", example = "JOHN DOE", required = true)
    private String cardEmbossedName;
    
    @NotNull(message = "Expiry date is required")
    @Future(message = "Expiry date must be in the future")
    @Schema(description = "Card expiry date", example = "2027-12-31", required = true)
    private LocalDate cardExpiryDate;
    
    @NotNull(message = "Active status is required")
    @Pattern(regexp = "^[YN]$", message = "Active status must be Y or N")
    @Schema(description = "Card active status (Y/N)", example = "Y", required = true)
    private String cardActiveStatus;
}
