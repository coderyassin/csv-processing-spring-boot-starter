package io.github.coderyassin.csv.processing.core.model;

/**
 * Enumeration of validation error severity levels.
 */
public enum ErrorSeverity {
    /**
     * Warning: validation issue that doesn't prevent processing but should be noted.
     */
    WARNING,

    /**
     * Error: standard validation failure.
     */
    ERROR,

    /**
     * Critical: severe validation failure that requires immediate attention.
     */
    CRITICAL
}
