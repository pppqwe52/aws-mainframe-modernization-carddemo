package com.carddemo.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.lang.reflect.Field;
import java.time.LocalDateTime;

/**
 * Validator implementation for ValidDateRange annotation
 * 
 * Requirements: 4.5
 */
public class DateRangeValidator implements ConstraintValidator<ValidDateRange, Object> {
    
    private String startDateField;
    private String endDateField;
    
    @Override
    public void initialize(ValidDateRange constraintAnnotation) {
        this.startDateField = constraintAnnotation.startDateField();
        this.endDateField = constraintAnnotation.endDateField();
    }
    
    @Override
    public boolean isValid(Object value, ConstraintValidatorContext context) {
        if (value == null) {
            return true;
        }
        
        try {
            Field startField = value.getClass().getDeclaredField(startDateField);
            Field endField = value.getClass().getDeclaredField(endDateField);
            
            startField.setAccessible(true);
            endField.setAccessible(true);
            
            LocalDateTime startDate = (LocalDateTime) startField.get(value);
            LocalDateTime endDate = (LocalDateTime) endField.get(value);
            
            // If either date is null, skip validation
            if (startDate == null || endDate == null) {
                return true;
            }
            
            // Start date must be before or equal to end date
            return !startDate.isAfter(endDate);
            
        } catch (NoSuchFieldException | IllegalAccessException e) {
            return false;
        }
    }
}
