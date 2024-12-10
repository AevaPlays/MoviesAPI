package com.kmbd.validator;

import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
/**
 * Custom validator for the @PastOrPresentString annotation.
 * Validates that a string represents a date in the past or present
 * and matches the "yyyy-MM-dd" format.
 */
public class PastOrPresentStringValidator implements ConstraintValidator<PastOrPresentString, String> {
    
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    /**
     * Initializes the validator. This method is called when the validator is instantiated.
     * 
     * Note: No specific initialization is needed here for this validator.
     */
    @Override
    public void initialize(PastOrPresentString constraintAnnotation) {
        /// No initialization required for this specific validator.
    }

    /**
     * Validates if the given date string is in the correct format ("yyyy-MM-dd")
     * and represents a date that is not in the future.
     * 
     * @param birthDateStr the date string to validate.
     * @param context      additional context for validation.
     * @return true if the string is null (ignored), correctly formatted, and not a future date;
     *         false otherwise.
     */
    @Override
    public boolean isValid(String birthDateStr, ConstraintValidatorContext context) {
        if(birthDateStr == null) {
            return true;
        }
        try {
            LocalDate birthDate = LocalDate.parse(birthDateStr, DATE_FORMATTER);
            return !birthDate.isAfter(LocalDate.now());
        } catch (DateTimeException e) {
            return false;
        }
    }

}