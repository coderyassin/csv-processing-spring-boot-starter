package io.github.coderyassin.csv.processing.core.exception;

/**
 * Exception hierarchy for CSV processing errors.
 * Separates technical errors from business validation errors.
 */
public abstract class CsvProcessingException extends RuntimeException {

    public CsvProcessingException(String message) {
        super(message);
    }

    public CsvProcessingException(String message, Throwable cause) {
        super(message, cause);
    }
}
