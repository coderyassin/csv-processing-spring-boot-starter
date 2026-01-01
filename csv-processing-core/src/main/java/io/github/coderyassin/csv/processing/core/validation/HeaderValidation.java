package io.github.coderyassin.csv.processing.core.validation;

/**
 * Header validation strategy constants.
 */
public enum HeaderValidation {
    /**
     * No header validation.
     */
    NONE,

    /**
     * Validate that headers exist.
     */
    EXISTS,

    /**
     * Validate headers exactly match expected names.
     */
    EXACT,

    /**
     * Validate headers contain required columns (order doesn't matter).
     */
    CONTAINS,

    /**
     * Validate headers case-insensitively.
     */
    CASE_INSENSITIVE
}
