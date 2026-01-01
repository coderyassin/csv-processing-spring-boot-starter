package io.github.coderyassin.csv.processing.core.validation;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Represents the immutable result of validating a single field.
 * This class encapsulates the validation outcome, field identifier, and error details if applicable.
 *
 * <p>A field can fail multiple validation rules simultaneously. This class supports collecting
 * all validation errors to provide comprehensive feedback to users.</p>
 *
 * <p>Follows the principle that a validation result is either valid (with no errors)
 * or invalid (with one or more associated errors). These two states are mutually exclusive.</p>
 *
 * @author Yassin
 * @version 2.0
 */
public final class ValidationResult {

    private final String fieldName;
    private final List<ValidationError> errors;
    private final boolean valid;

    private ValidationResult(String fieldName, List<ValidationError> errors, boolean valid) {
        this.fieldName = Objects.requireNonNull(fieldName, "fieldName cannot be null");
        this.errors = errors != null && !errors.isEmpty()
                ? Collections.unmodifiableList(new ArrayList<>(errors))
                : Collections.emptyList();
        this.valid = valid;

        validateInvariants();
    }

    /**
     * Validates the internal consistency of the validation result.
     * Ensures that valid results have no errors and invalid results have at least one error.
     */
    private void validateInvariants() {
        if (valid && !errors.isEmpty()) {
            throw new IllegalStateException(
                    "Invalid state: a valid result cannot have errors. Field: " + fieldName);
        }
        if (!valid && errors.isEmpty()) {
            throw new IllegalStateException(
                    "Invalid state: an invalid result must have at least one error. Field: " + fieldName);
        }
    }

    public String getFieldName() {
        return fieldName;
    }

    /**
     * Returns an unmodifiable list of validation errors.
     *
     * @return immutable list of errors (empty if valid)
     */
    public List<ValidationError> getErrors() {
        return errors;
    }

    /**
     * Returns the first error if present.
     * Useful when you only need to display one error message.
     *
     * @return the first error, or null if valid
     */
    public ValidationError getFirstError() {
        return errors.isEmpty() ? null : errors.get(0);
    }

    /**
     * Returns the primary error message (first error).
     *
     * @return the first error message, or null if valid
     */
    public String getErrorMessage() {
        ValidationError first = getFirstError();
        return first != null ? first.getMessage() : null;
    }

    /**
     * Returns all error messages concatenated.
     *
     * @return concatenated error messages, or empty string if valid
     */
    public String getAllErrorMessages() {
        return errors.stream()
                .map(ValidationError::getMessage)
                .collect(Collectors.joining("; "));
    }

    /**
     * Returns all error messages as a list.
     *
     * @return list of error messages (empty if valid)
     */
    public List<String> getErrorMessagesList() {
        return errors.stream()
                .map(ValidationError::getMessage)
                .collect(Collectors.toList());
    }

    public boolean isValid() {
        return valid;
    }

    /**
     * Checks if this validation result represents a failure.
     *
     * @return true if the validation failed
     */
    public boolean isInvalid() {
        return !valid;
    }

    /**
     * Returns the number of validation errors.
     *
     * @return count of errors (0 if valid)
     */
    public int getErrorCount() {
        return errors.size();
    }

    /**
     * Checks if there are multiple validation errors.
     *
     * @return true if there are 2 or more errors
     */
    public boolean hasMultipleErrors() {
        return errors.size() > 1;
    }

    /**
     * Checks if a specific error code is present.
     *
     * @param errorCode the error code to check
     * @return true if an error with this code exists
     */
    public boolean hasErrorCode(String errorCode) {
        return errors.stream()
                .anyMatch(e -> Objects.equals(e.getCode(), errorCode));
    }

    /**
     * Filters errors by error code.
     *
     * @param errorCode the error code to filter by
     * @return list of errors matching the code
     */
    public List<ValidationError> getErrorsByCode(String errorCode) {
        return errors.stream()
                .filter(e -> Objects.equals(e.getCode(), errorCode))
                .collect(Collectors.toList());
    }

    /**
     * Applies an action if the validation failed.
     * Useful for functional-style error handling.
     *
     * @param action the action to execute with all errors
     * @return this ValidationResult for chaining
     */
    public ValidationResult ifInvalid(java.util.function.Consumer<List<ValidationError>> action) {
        if (!valid) {
            action.accept(errors);
        }
        return this;
    }

    /**
     * Applies an action if the validation passed.
     * Useful for functional-style success handling.
     *
     * @param action the action to execute
     * @return this ValidationResult for chaining
     */
    public ValidationResult ifValid(Runnable action) {
        if (valid) {
            action.run();
        }
        return this;
    }

    /**
     * Maps this result to a value based on its validity.
     *
     * @param <T> the type of the result
     * @param validMapper function to apply if valid
     * @param invalidMapper function to apply if invalid with the errors
     * @return the mapped value
     */
    public <T> T map(java.util.function.Supplier<T> validMapper,
                     java.util.function.Function<List<ValidationError>, T> invalidMapper) {
        return valid ? validMapper.get() : invalidMapper.apply(errors);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ValidationResult that = (ValidationResult) o;
        return valid == that.valid &&
                Objects.equals(fieldName, that.fieldName) &&
                Objects.equals(errors, that.errors);
    }

    @Override
    public int hashCode() {
        return Objects.hash(fieldName, errors, valid);
    }

    @Override
    public String toString() {
        if (valid) {
            return "ValidationResult{fieldName='" + fieldName + "', status=VALID}";
        }
        return "ValidationResult{" +
                "fieldName='" + fieldName + '\'' +
                ", status=INVALID" +
                ", errorCount=" + errors.size() +
                ", errors=" + getAllErrorMessages() +
                '}';
    }

    /**
     * Creates a valid validation result.
     *
     * @param fieldName the name of the field that was validated
     * @return a valid ValidationResult with no errors
     * @throws NullPointerException if fieldName is null
     */
    public static ValidationResult valid(String fieldName) {
        return new ValidationResult(fieldName, Collections.emptyList(), true);
    }

    /**
     * Creates an invalid validation result with a single error.
     *
     * @param fieldName the name of the field that failed validation
     * @param error the validation error details
     * @return an invalid ValidationResult with the specified error
     * @throws NullPointerException if fieldName or error is null
     */
    public static ValidationResult invalid(String fieldName, ValidationError error) {
        Objects.requireNonNull(error, "error cannot be null for invalid result");
        return new ValidationResult(fieldName, Collections.singletonList(error), false);
    }

    /**
     * Creates an invalid validation result with multiple errors.
     *
     * @param fieldName the name of the field that failed validation
     * @param errors the list of validation errors
     * @return an invalid ValidationResult with the specified errors
     * @throws NullPointerException if fieldName or errors is null
     * @throws IllegalArgumentException if errors list is empty
     */
    public static ValidationResult invalid(String fieldName, List<ValidationError> errors) {
        Objects.requireNonNull(errors, "errors cannot be null");
        if (errors.isEmpty()) {
            throw new IllegalArgumentException("errors list cannot be empty for invalid result");
        }
        return new ValidationResult(fieldName, errors, false);
    }

    /**
     * Creates an invalid validation result with an error message.
     * Convenience method that creates a ValidationError internally.
     *
     * @param fieldName the name of the field that failed validation
     * @param errorMessage the error message
     * @return an invalid ValidationResult
     * @throws NullPointerException if fieldName or errorMessage is null
     */
    public static ValidationResult invalid(String fieldName, String errorMessage) {
        Objects.requireNonNull(errorMessage, "errorMessage cannot be null");
        ValidationError error = ValidationError.of(errorMessage);
        return invalid(fieldName, error);
    }

    /**
     * Creates an invalid validation result with an error code and message.
     *
     * @param fieldName the name of the field that failed validation
     * @param errorCode the error code
     * @param errorMessage the error message
     * @return an invalid ValidationResult
     * @throws NullPointerException if any parameter is null
     */
    public static ValidationResult invalid(String fieldName, String errorCode, String errorMessage) {
        Objects.requireNonNull(errorCode, "errorCode cannot be null");
        Objects.requireNonNull(errorMessage, "errorMessage cannot be null");
        ValidationError error = ValidationError.of(errorCode, errorMessage);
        return invalid(fieldName, error);
    }

    /**
     * Creates a builder for constructing a ValidationResult.
     * Useful when you need to accumulate multiple errors progressively.
     *
     * @return a new builder
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Builder for ValidationResult.
     * Particularly useful for accumulating multiple validation errors.
     */
    public static final class Builder {
        private String fieldName;
        private List<ValidationError> errors = new ArrayList<>();
        private Boolean valid;

        private Builder() {
        }

        /**
         * Sets the field name.
         *
         * @param fieldName the field name (required)
         * @return this builder for chaining
         */
        public Builder fieldName(String fieldName) {
            this.fieldName = fieldName;
            return this;
        }

        /**
         * Adds a single validation error.
         *
         * @param error the validation error to add
         * @return this builder for chaining
         */
        public Builder addError(ValidationError error) {
            Objects.requireNonNull(error, "error cannot be null");
            this.errors.add(error);
            return this;
        }

        /**
         * Adds a validation error with message only.
         *
         * @param errorMessage the error message
         * @return this builder for chaining
         */
        public Builder addError(String errorMessage) {
            Objects.requireNonNull(errorMessage, "errorMessage cannot be null");
            this.errors.add(ValidationError.of(errorMessage));
            return this;
        }

        /**
         * Adds a validation error with code and message.
         *
         * @param errorCode the error code
         * @param errorMessage the error message
         * @return this builder for chaining
         */
        public Builder addError(String errorCode, String errorMessage) {
            Objects.requireNonNull(errorCode, "errorCode cannot be null");
            Objects.requireNonNull(errorMessage, "errorMessage cannot be null");
            this.errors.add(ValidationError.of(errorCode, errorMessage));
            return this;
        }

        /**
         * Adds multiple validation errors.
         *
         * @param errors the errors to add
         * @return this builder for chaining
         */
        public Builder addErrors(List<ValidationError> errors) {
            Objects.requireNonNull(errors, "errors cannot be null");
            this.errors.addAll(errors);
            return this;
        }

        /**
         * Sets all errors at once, replacing any previously added.
         *
         * @param errors the complete list of errors
         * @return this builder for chaining
         */
        public Builder errors(List<ValidationError> errors) {
            this.errors = errors != null ? new ArrayList<>(errors) : new ArrayList<>();
            return this;
        }

        /**
         * Marks this result as valid and clears any errors.
         *
         * @return this builder for chaining
         */
        public Builder markValid() {
            this.valid = true;
            this.errors.clear();
            return this;
        }

        /**
         * Marks this result as invalid.
         * Errors must be added separately.
         *
         * @return this builder for chaining
         */
        public Builder markInvalid() {
            this.valid = false;
            return this;
        }

        /**
         * Builds the ValidationResult instance.
         * If validity is not explicitly set, it will be inferred from the presence of errors.
         *
         * @return a new immutable ValidationResult
         * @throws NullPointerException if fieldName is not set
         * @throws IllegalStateException if the state is inconsistent
         */
        public ValidationResult build() {
            Objects.requireNonNull(fieldName, "fieldName must be set");

            // Auto-infer validity if not explicitly set
            if (valid == null) {
                valid = errors.isEmpty();
            }

            return new ValidationResult(fieldName, errors, valid);
        }
    }
}