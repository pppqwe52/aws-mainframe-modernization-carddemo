package com.carddemo.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

/**
 * Custom validation annotation for amount range validation
 * Ensures that minimum amount is less than or equal to maximum amount
 * 
 * Requirements: 4.5
 */
@Target({ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = AmountRangeValidator.class)
@Documented
public @interface ValidAmountRange {
    
    String message() default "Minimum amount must be less than or equal to maximum amount";
    
    Class<?>[] groups() default {};
    
    Class<? extends Payload>[] payload() default {};
    
    String minAmountField() default "minAmount";
    
    String maxAmountField() default "maxAmount";
}
