package io.github.coderyassin.csv.processing.core.validation;

// =========================================================================
// VALIDATION MODE CONSTANTS
// =========================================================================

/**
 * Validation mode constants defining overall validation strategy.
 */
public enum ValidationMode {
    /**
     * Strict validation: Any error causes immediate failure.
     */
    STRICT,

    /**
     * Lenient validation: Continue processing despite errors, collect all issues.
     */
    LENIENT,

    /**
     * Adaptive validation: Adjust strictness based on error rate or content.
     */
    ADAPTIVE,

    /**
     * Sampling validation: Validate only a subset of records.
     */
    SAMPLING
}