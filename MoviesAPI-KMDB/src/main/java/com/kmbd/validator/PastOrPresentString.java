package com.kmbd.validator;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

// Marks this interface as a custom validation annotation.
@Documented
// Specifies that this annotation will use a custom validator, defined by PastOrPresentStringValidator.class.
@Constraint(validatedBy = PastOrPresentStringValidator.class)
// Defines the targets where this annotation can be applied (fields, methods, and parameters).
@Target({ElementType.FIELD, ElementType.METHOD, ElementType.PARAMETER})
// Specifies that this annotation will be available at runtime for validation purposes.
@Retention(RetentionPolicy.RUNTIME)
public @interface PastOrPresentString {
    /**
     * The default error message to display when validation fails.
     * Can be overridden when applying the annotation.
     */
    String message() default "Birth date must be a past or present date in yyyy-MM-dd format";
    /**
     * Allows specifying validation groups.
     * Useful for categorizing validations, especially in complex validation scenarios.
     */
    Class<?>[] groups() default {};
    /**
     * Allows attaching custom metadata or context information to the validation.
     * Typically used for advanced use cases like integrating with frameworks.
     */
    Class<? extends Payload>[] payload() default {};

}