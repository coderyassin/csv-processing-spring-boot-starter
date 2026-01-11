package io.github.coderyassin.csv.processing.core.validation;

import io.github.coderyassin.csv.processing.core.context.CsvValidationContext;
import io.github.coderyassin.csv.processing.core.model.CsvLine;

import java.io.IOException;

/**
 * Validates CSV content at different levels of granularity.
 * Follows the Chain of Responsibility pattern with support for:
 * - File-level validation (headers, structure, encoding)
 * - Line-level validation (business rules, data integrity)
 * - Field-level validation (format, constraints, domain rules)
 *
 * Implementations can be composed to create complex validation pipelines.
 */
public interface CsvValidator {

    /**
     * Validates the entire CSV file before line-by-line processing begins.
     * This is typically used for structural validation (headers, encoding, etc.).
     *
     * Design Considerations:
     * - Should perform fast, non-blocking checks
     * - Can read file headers without loading entire file
     * - Should not modify the input stream/reader state
     *
     * @param context the validation context containing file metadata and access to CSV content
     * @return ValidationResult indicating success or failure with detailed messages
     * @throws IOException if there's an error reading the CSV file
     */
    ValidationResult validateFile(CsvValidationContext context) throws IOException;

    /**
     * Validates a single CSV line/record.
     * This is where most business logic validation occurs.
     *
     * Design Considerations:
     * - Should be stateless and thread-safe
     * - Can validate cross-field dependencies
     * - Should not have side effects
     *
     * @param line the CSV line/record to validate
     * @param context the validation context with access to configuration and previous lines
     * @return ValidationResult for this specific line
     */
    ValidationResult validateLine(CsvLine line, CsvValidationContext context);

    /**
     * Validates a single field within a CSV line.
     * Used for atomic validation rules (format, length, type, etc.).
     *
     * @param fieldName the name/header of the field being validated
     * @param fieldValue the raw field value as a string
     * @param context the validation context with field metadata and rules
     * @return ValidationResult for this specific field
     */
    ValidationResult validateField(String fieldName, String fieldValue, CsvValidationContext context);

    /**
     * Returns the priority/order of this validator in a validation chain.
     * Lower numbers execute first. Useful for dependency ordering.
     *
     * Example:
     * - Structural validators (priority 0)
     * - Format validators (priority 100)
     * - Business rule validators (priority 200)
     *
     * @return the priority value (default: 0)
     */
    default int getPriority() {
        return 0;
    }

    /**
     * Determines if this validator should be skipped for the given CSV content.
     * Useful for conditional validation based on file headers or configuration.
     *
     * @param context the validation context
     * @return true if validator should be skipped, false otherwise
     */
    default boolean shouldSkip(CsvValidationContext context) {
        return false;
    }

    /**
     * Hook method called before validation begins.
     * Useful for initializing validator state or loading reference data.
     *
     * @param context the validation context
     */
    default void onValidationStart(CsvValidationContext context) {
        // Default implementation does nothing
    }

    /**
     * Hook method called after all validation completes.
     * Useful for cleanup or aggregating validation statistics.
     *
     * @param context the validation context
     * @param overallResult the aggregated validation result
     */
    default void onValidationComplete(CsvValidationContext context, ValidationResult overallResult) {
        // Default implementation does nothing
    }

    /**
     * Validator metadata for logging, monitoring, and dynamic configuration.
     *
     * @return metadata describing this validator
     */
    default ValidatorMetadata getMetadata() {
        return new ValidatorMetadata(this.getClass().getSimpleName(), "GENERIC");
    }

}
