package io.github.coderyassin.csv.processing.core.validation;

import io.github.coderyassin.csv.processing.core.model.ErrorSeverity;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Represents an immutable validation error with code, message, and optional context.
 * This class encapsulates all information about a validation failure.
 *
 * <p>Validation errors can include additional context data (e.g., expected vs actual values,
 * constraints, etc.) to provide detailed feedback for debugging and user messaging.</p>
 *
 * @author Yassin
 * @version 1.0
 */
public final class ValidationError {

    private final String code;
    private final String message;
    private final Map<String, Object> context;
    private final ErrorSeverity severity;

    private ValidationError(Builder builder) {
        this.code = builder.code;
        this.message = Objects.requireNonNull(builder.message, "message cannot be null");
        this.context = builder.context != null && !builder.context.isEmpty()
                ? Map.copyOf(builder.context)
                : Collections.emptyMap();
        this.severity = builder.severity != null ? builder.severity : ErrorSeverity.ERROR;

        validateMessage();
    }

    private void validateMessage() {
        if (message.trim().isEmpty()) {
            throw new IllegalArgumentException("message cannot be empty or blank");
        }
    }

    /**
     * Returns the error code.
     * Can be null if no specific code is assigned.
     *
     * @return the error code, or null
     */
    public String getCode() {
        return code;
    }

    /**
     * Returns the error message.
     *
     * @return the error message (never null or empty)
     */
    public String getMessage() {
        return message;
    }

    /**
     * Returns the error severity level.
     *
     * @return the severity (defaults to ERROR)
     */
    public ErrorSeverity getSeverity() {
        return severity;
    }

    /**
     * Returns an unmodifiable view of the error context.
     * Context can contain additional details like expected values, constraints, etc.
     *
     * @return immutable map of context data (empty if no context)
     */
    public Map<String, Object> getContext() {
        return context;
    }

    /**
     * Checks if this error has a code.
     *
     * @return true if a code is present
     */
    public boolean hasCode() {
        return code != null && !code.trim().isEmpty();
    }

    /**
     * Checks if this error has context data.
     *
     * @return true if context is not empty
     */
    public boolean hasContext() {
        return !context.isEmpty();
    }

    /**
     * Retrieves a specific context value.
     *
     * @param key the context key
     * @return the value, or null if not present
     */
    public Object getContextValue(String key) {
        return context.get(key);
    }

    /**
     * Retrieves a specific context value with type casting.
     *
     * @param <T> the expected type
     * @param key the context key
     * @param type the expected class type
     * @return the typed value, or null if not present or wrong type
     */
    @SuppressWarnings("unchecked")
    public <T> T getContextValue(String key, Class<T> type) {
        Object value = context.get(key);
        if (value != null && type.isInstance(value)) {
            return (T) value;
        }
        return null;
    }

    /**
     * Checks if this is a warning (not an error).
     *
     * @return true if severity is WARNING
     */
    public boolean isWarning() {
        return severity == ErrorSeverity.WARNING;
    }

    /**
     * Checks if this is a critical error.
     *
     * @return true if severity is CRITICAL
     */
    public boolean isCritical() {
        return severity == ErrorSeverity.CRITICAL;
    }

    /**
     * Returns a formatted error message including code if present.
     * Format: "[CODE] message" or just "message" if no code.
     *
     * @return formatted error message
     */
    public String getFormattedMessage() {
        return hasCode() ? "[" + code + "] " + message : message;
    }

    /**
     * Returns a detailed string representation including context.
     *
     * @return detailed error information
     */
    public String toDetailedString() {
        StringBuilder sb = new StringBuilder();
        sb.append(getFormattedMessage());

        if (severity != ErrorSeverity.ERROR) {
            sb.append(" (").append(severity).append(")");
        }

        if (hasContext()) {
            sb.append(" - Context: ").append(context);
        }

        return sb.toString();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ValidationError that = (ValidationError) o;
        return Objects.equals(code, that.code) &&
                Objects.equals(message, that.message) &&
                Objects.equals(context, that.context) &&
                severity == that.severity;
    }

    @Override
    public int hashCode() {
        return Objects.hash(code, message, context, severity);
    }

    @Override
    public String toString() {
        return "ValidationError{" +
                "code='" + code + '\'' +
                ", message='" + message + '\'' +
                ", severity=" + severity +
                (hasContext() ? ", contextSize=" + context.size() : "") +
                '}';
    }

    /**
     * Creates a simple validation error with only a message.
     *
     * @param message the error message
     * @return a new ValidationError
     * @throws NullPointerException if message is null
     */
    public static ValidationError of(String message) {
        return builder().message(message).build();
    }

    /**
     * Creates a validation error with code and message.
     *
     * @param code the error code
     * @param message the error message
     * @return a new ValidationError
     * @throws NullPointerException if message is null
     */
    public static ValidationError of(String code, String message) {
        return builder().code(code).message(message).build();
    }

    /**
     * Creates a validation error with code, message, and severity.
     *
     * @param code the error code
     * @param message the error message
     * @param severity the error severity
     * @return a new ValidationError
     * @throws NullPointerException if message is null
     */
    public static ValidationError of(String code, String message, ErrorSeverity severity) {
        return builder().code(code).message(message).severity(severity).build();
    }

    /**
     * Creates a warning validation error.
     *
     * @param code the warning code
     * @param message the warning message
     * @return a new ValidationError with WARNING severity
     */
    public static ValidationError warning(String code, String message) {
        return of(code, message, ErrorSeverity.WARNING);
    }

    /**
     * Creates a critical validation error.
     *
     * @param code the error code
     * @param message the error message
     * @return a new ValidationError with CRITICAL severity
     */
    public static ValidationError critical(String code, String message) {
        return of(code, message, ErrorSeverity.CRITICAL);
    }

    /**
     * Creates a builder for constructing a ValidationError.
     *
     * @return a new builder
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Builder for ValidationError following the Builder pattern.
     * Enables fluent and flexible construction with optional context data.
     */
    public static final class Builder {
        private String code;
        private String message;
        private Map<String, Object> context;
        private ErrorSeverity severity;

        private Builder() {
        }

        /**
         * Sets the error code.
         *
         * @param code the error code (optional)
         * @return this builder for chaining
         */
        public Builder code(String code) {
            this.code = code;
            return this;
        }

        /**
         * Sets the error message.
         *
         * @param message the error message (required)
         * @return this builder for chaining
         */
        public Builder message(String message) {
            this.message = message;
            return this;
        }

        /**
         * Sets the error severity.
         *
         * @param severity the severity level (defaults to ERROR)
         * @return this builder for chaining
         */
        public Builder severity(ErrorSeverity severity) {
            this.severity = severity;
            return this;
        }

        /**
         * Sets the entire context map.
         *
         * @param context map of context data
         * @return this builder for chaining
         */
        public Builder context(Map<String, Object> context) {
            this.context = context != null ? new HashMap<>(context) : new HashMap<>();
            return this;
        }

        /**
         * Adds a single context entry.
         *
         * @param key the context key
         * @param value the context value
         * @return this builder for chaining
         */
        public Builder addContext(String key, Object value) {
            if (this.context == null) {
                this.context = new HashMap<>();
            }
            this.context.put(key, value);
            return this;
        }

        /**
         * Adds expected value to context.
         * Convenience method for common validation scenarios.
         *
         * @param expectedValue the expected value
         * @return this builder for chaining
         */
        public Builder expectedValue(Object expectedValue) {
            return addContext("expected", expectedValue);
        }

        /**
         * Adds actual value to context.
         * Convenience method for common validation scenarios.
         *
         * @param actualValue the actual value received
         * @return this builder for chaining
         */
        public Builder actualValue(Object actualValue) {
            return addContext("actual", actualValue);
        }

        /**
         * Adds constraint information to context.
         *
         * @param constraintName the constraint name (e.g., "minLength", "maxValue")
         * @param constraintValue the constraint value
         * @return this builder for chaining
         */
        public Builder constraint(String constraintName, Object constraintValue) {
            return addContext("constraint_" + constraintName, constraintValue);
        }

        /**
         * Builds the ValidationError instance.
         *
         * @return a new immutable ValidationError
         * @throws NullPointerException if message is null
         * @throws IllegalArgumentException if message is blank
         */
        public ValidationError build() {
            return new ValidationError(this);
        }
    }
}
