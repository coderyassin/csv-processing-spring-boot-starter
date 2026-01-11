package io.github.coderyassin.csv.processing.core.processor;

import io.github.coderyassin.csv.processing.core.exception.CsvProcessingException;
import io.github.coderyassin.csv.processing.core.exception.CsvValidationException;
import io.github.coderyassin.csv.processing.core.model.LineResult;
import org.jspecify.annotations.NonNull;

/**
 * Defines the contract for processing CSV files in a modular, extensible system.
 * This interface follows the Strategy Pattern, allowing different implementations
 * for various CSV formats, validation rules, and business requirements.
 *
 * Key Design Principles:
 * - Single Responsibility: Each processor handles one specific CSV format/requirement
 * - Open/Closed: New processors can be added without modifying existing ones
 * - Dependency Inversion: Higher-level modules depend on this abstraction
 */
public interface CsvProcessor {

    /**
     * Processes a CSV file according to the provided request specifications.
     * This is the core operation that transforms raw CSV data into structured,
     * validated business entities.
     *
     * Design Considerations:
     * 1. Thread Safety: Implementations must be thread-safe if used in concurrent contexts
     * 2. Resource Management: Implementations must handle resource cleanup (streams, readers)
     * 3. Error Handling: Should not throw unchecked exceptions for business errors
     * 4. Idempotency: Processing the same request should yield the same result
     *
     * @param request the processing request containing file details, configuration,
     *                and processing parameters. Must not be null.
     * @return a complete processing result containing metadata, line results,
     *         and overall validity status. Never returns null.
     * @throws NullPointerException if the request is null
     * @throws CsvProcessingException if a technical error occurs during processing
     *         (e.g., I/O errors, malformed CSV). Business validation errors should
     *         be captured in the returned result, not thrown as exceptions.
     */
    CsvProcessingResult process(@NonNull CsvProcessingRequest request);

    /**
     * Checks if this processor supports the given request.
     * Used by factory or routing mechanisms to select the appropriate processor.
     * This enables a Chain of Responsibility or Strategy selection pattern.
     *
     * Example criteria:
     * - CSV file format/version
     * - Required columns/headers
     * - Business domain (e.g., invoices, customers, inventory)
     * - Processing mode (strict vs. lenient)
     *
     * @param request the processing request to evaluate
     * @return true if this processor can handle the request, false otherwise
     */
    default boolean supports(CsvProcessingRequest request) {
        return true; // Default implementation accepts all requests
    }

    /**
     * Returns the priority of this processor when multiple processors
     * support the same request. Higher values indicate higher priority.
     * Used in composite or chain-of-responsibility scenarios.
     *
     * Design Pattern Integration:
     * - Chain of Responsibility: Determines processor order
     * - Composite: Helps in dynamic processor selection
     *
     * @return the priority level (default is 0)
     */
    default int getPriority() {
        return 0;
    }

    /**
     * Returns metadata about this processor for logging, monitoring,
     * and dynamic configuration purposes.
     *
     * @return processor metadata including name, version, and capabilities
     */
    default ProcessorMetadata getMetadata() {
        return new ProcessorMetadata(this.getClass().getSimpleName());
    }

    /**
     * Validates that the processor can handle the request before processing.
     * Performs pre-flight checks to avoid expensive processing on invalid requests.
     * Throws ValidationException if the request is incompatible with this processor.
     *
     * @param request the request to validate
     * @throws CsvValidationException if the request is not compatible with this processor
     */
    default void validateRequest(CsvProcessingRequest request) {
        // Default implementation does nothing
        // Override to add specific validation logic
    }

    /**
     * Hook method called before processing begins.
     * Useful for initialization, logging, or metrics collection.
     *
     * @param request the request that will be processed
     */
    default void preProcess(CsvProcessingRequest request) {
        // Default implementation does nothing
        // Override to add pre-processing logic
    }

    /**
     * Hook method called after processing completes, regardless of success or failure.
     * Useful for cleanup, resource release, or final logging.
     *
     * @param request the original processing request
     * @param result the processing result (may be null if processing failed with exception)
     * @param exception any exception that occurred during processing (null if successful)
     */
    default void postProcess(CsvProcessingRequest request, CsvProcessingResult result, Exception exception) {
        // Default implementation does nothing
        // Override to add post-processing logic
    }

    /**
     * Creates a defensive copy of the request to prevent mutation during processing.
     * Important for thread safety and predictable behavior in concurrent environments.
     *
     * @param request the original request
     * @return an immutable copy of the request
     */
    default CsvProcessingRequest createImmutableRequest(CsvProcessingRequest request) {
        return request; // Default assumes request is already immutable
        // Override if request is mutable and needs protection
    }

    /**
     * Factory method for creating the appropriate LineResult builder.
     * Allows processors to customize LineResult creation for specific needs.
     *
     * @param lineNumber the line number being processed
     * @param rawLine the raw CSV line text (for debugging/error context)
     * @return a configured LineResult.Builder instance
     */
    default LineResult.Builder createLineResultBuilder(int lineNumber, String rawLine) {
        return new LineResult.Builder(lineNumber);
    }
}

