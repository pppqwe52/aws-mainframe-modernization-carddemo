package com.carddemo.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.lang.reflect.Field;
import java.math.BigDecimal;

/**
 * Validator implementation for ValidAmountRange annotation
 * 
 * Requirements: 4.5
 */
public class AmountRangeValidator implements ConstraintValidator<ValidAmountRange, Object> {
    
    private String minAmountField;
    private String maxAmountField;
    
    @Override
    public void initialize(ValidAmountRange constraintAnnotation) {
        this.minAmountField = constraintAnnotation.minAmountField();
        this.maxAmountField = constraintAnnotation.maxAmountField();
    }
    
    @Override
    public boolean isValid(Object value, ConstraintValidatorContext context) {
        if (value == null) {
            return true;
        }
        
        try {
            Field minField = value.getClass().getDeclaredField(minAmountField);
            Field maxField = value.getClass().getDeclaredField(maxAmountField);
            
            minField.setAccessible(true);
            maxField.setAccessible(true);
            
            BigDecimal minAmount = (BigDecimal) minField.get(value);
            BigDecimal maxAmount = (BigDecimal) maxField.get(value);
            
            // If either amount is null, skip validation
            if (minAmount == null || maxAmount == null) {
                return true;
            }
            
            // Min amount must be less than or equal to max amount
            return minAmount.compareTo(maxAmount) <= 0;
            
        } catch (NoSuchFieldException | IllegalAccessException e) {
            return false;
        }
    }
}
