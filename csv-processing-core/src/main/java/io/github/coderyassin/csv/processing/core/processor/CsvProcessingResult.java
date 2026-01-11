package io.github.coderyassin.csv.processing.core.processor;

import io.github.coderyassin.csv.processing.core.model.FileMetadata;
import io.github.coderyassin.csv.processing.core.model.LineResult;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Represents the comprehensive result of a CSV file processing operation.
 * This immutable class aggregates metadata, individual line results, and overall file validity.
 * It follows the Immutable Object pattern and provides a rich domain-specific API.
 */
public final class CsvProcessingResult {

    private final FileMetadata fileMetadata;
    private final List<LineResult> lineResults;
    private final boolean fileValid;

    /**
     * Private constructor to enforce immutability and controlled creation.
     * Use the Builder pattern for instance creation.
     */
    private CsvProcessingResult(Builder builder) {
        this.fileMetadata = builder.fileMetadata;
        this.lineResults = List.copyOf(builder.lineResults);
        this.fileValid = builder.fileValid;
    }

    public static Builder builder(FileMetadata fileMetadata) {
        return new Builder(fileMetadata);
    }

    // =========================================================================
    // BUILDER PATTERN: Provides a fluent API for constructing immutable instances
    // =========================================================================

    /**
     * Builder for creating CsvProcessingResult instances.
     * Ensures all required fields are set and provides sensible defaults.
     */
    public static class Builder {
        private final FileMetadata fileMetadata;
        private List<LineResult> lineResults = new ArrayList<>();
        private boolean fileValid = true;

        /**
         * Creates a new Builder with the required file metadata.
         *
         * @param fileMetadata metadata about the processed file (must not be null)
         * @throws NullPointerException if fileMetadata is null
         */
        public Builder(FileMetadata fileMetadata) {
            this.fileMetadata = Objects.requireNonNull(fileMetadata, "File metadata cannot be null");
        }

        /**
         * Adds a single line result to the processing result.
         * Automatically updates the overall file validity based on the line's validity.
         *
         * @param lineResult the result of processing a single CSV line
         * @return this builder for method chaining
         * @throws NullPointerException if lineResult is null
         */
        public Builder withLineResult(LineResult lineResult) {
            Objects.requireNonNull(lineResult, "Line result cannot be null");
            this.lineResults.add(lineResult);
            this.fileValid = this.fileValid && lineResult.isValid();
            return this;
        }

        /**
         * Adds multiple line results to the processing result.
         * Updates overall file validity based on all line validities.
         *
         * @param lineResults collection of line results to add
         * @return this builder for method chaining
         * @throws NullPointerException if lineResults or any element is null
         */
        public Builder withLineResults(Collection<LineResult> lineResults) {
            Objects.requireNonNull(lineResults, "Line results cannot be null");
            for (LineResult lineResult : lineResults) {
                withLineResult(lineResult);
            }
            return this;
        }

        /**
         * Explicitly sets the overall file validity.
         * Useful when file-level validation exists beyond line-level validation.
         *
         * @param fileValid the overall validity status of the file
         * @return this builder for method chaining
         */
        public Builder withFileValidity(boolean fileValid) {
            this.fileValid = fileValid;
            return this;
        }

        /**
         * Builds and returns an immutable CsvProcessingResult instance.
         *
         * @return a new immutable CsvProcessingResult
         */
        public CsvProcessingResult build() {
            return new CsvProcessingResult(this);
        }
    }

    // =========================================================================
    // ACCESSOR METHODS: Provide controlled access to internal state
    // =========================================================================

    /**
     * Returns the metadata associated with the processed file.
     *
     * @return immutable file metadata
     */
    public FileMetadata getFileMetadata() {
        return fileMetadata;
    }

    /**
     * Returns an unmodifiable view of all line processing results.
     *
     * @return immutable list of line results
     */
    public List<LineResult> getLineResults() {
        return lineResults;
    }

    /**
     * Returns the overall validity status of the processed file.
     * A file is valid only if all its lines are valid and there are no file-level errors.
     *
     * @return true if the entire file is valid, false otherwise
     */
    public boolean isFileValid() {
        return fileValid;
    }

    // =========================================================================
    // DOMAIN-SPECIFIC QUERY METHODS: Provide business-oriented operations
    // =========================================================================

    /**
     * Returns the total number of lines processed in the CSV file.
     *
     * @return count of all processed lines
     */
    public int getTotalLineCount() {
        return lineResults.size();
    }

    /**
     * Returns the number of valid lines in the CSV file.
     *
     * @return count of lines that passed validation
     */
    public int getValidLineCount() {
        return (int) lineResults.stream()
                .filter(LineResult::isValid)
                .count();
    }

    /**
     * Returns the number of invalid lines in the CSV file.
     *
     * @return count of lines that failed validation
     */
    public int getInvalidLineCount() {
        return (int) lineResults.stream()
                .filter(lineResult -> !lineResult.isValid())
                .count();
    }

    /**
     * Returns all lines that failed validation.
     *
     * @return immutable list of invalid line results
     */
    public List<LineResult> getInvalidLines() {
        return lineResults.stream()
                .filter(lineResult -> !lineResult.isValid())
                .collect(Collectors.toUnmodifiableList());
    }

    /**
     * Returns all lines that passed validation.
     *
     * @return immutable list of valid line results
     */
    public List<LineResult> getValidLines() {
        return lineResults.stream()
                .filter(LineResult::isValid)
                .collect(Collectors.toUnmodifiableList());
    }

    /**
     * Calculates the success rate of the CSV processing.
     *
     * @return percentage of valid lines (0.0 to 1.0), or 1.0 if there are no lines
     */
    public double getSuccessRate() {
        if (lineResults.isEmpty()) {
            return 1.0;
        }
        return (double) getValidLineCount() / lineResults.size();
    }

    /**
     * Checks if the file contains any validation errors.
     * More semantic alternative to !isFileValid().
     *
     * @return true if at least one line is invalid, false otherwise
     */
    public boolean hasErrors() {
        return !fileValid;
    }

    /**
     * Retrieves a specific line result by its line number (1-indexed).
     *
     * @param lineNumber the line number to retrieve (starting from 1)
     * @return Optional containing the line result if found, empty otherwise
     * @throws IllegalArgumentException if lineNumber is less than 1
     */
    public Optional<LineResult> getLineResult(int lineNumber) {
        if (lineNumber < 1) {
            throw new IllegalArgumentException("Line number must be positive");
        }
        return lineResults.stream()
                .filter(line -> line.getLineNumber() == lineNumber)
                .findFirst();
    }

    /**
     * Aggregates all validation errors across all lines by field name.
     * Useful for generating comprehensive error reports.
     *
     * @return map where keys are field names and values are lists of error messages
     */
    public Map<String, List<String>> getAllErrorsByField() {
        return lineResults.stream()
                .filter(lineResult -> !lineResult.isValid())
                .flatMap(lineResult -> lineResult.getErrorsByField().entrySet().stream())
                .collect(Collectors.groupingBy(
                        Map.Entry::getKey,
                        Collectors.flatMapping(
                                entry -> entry.getValue().stream(),
                                Collectors.toList()
                        )
                ));
    }

    /**
     * Returns a summary of the processing result suitable for logging or UI display.
     *
     * @return human-readable summary of the processing outcome
     */
    public String getProcessingSummary() {
        return String.format(
                "File: %s | Total Lines: %d | Valid: %d | Invalid: %d | Success Rate: %.1f%%",
                fileMetadata.getFileName(),
                getTotalLineCount(),
                getValidLineCount(),
                getInvalidLineCount(),
                getSuccessRate() * 100
        );
    }

    // =========================================================================
    // TRANSFORMATION METHODS: Create new instances based on existing ones
    // =========================================================================

    /**
     * Creates a new CsvProcessingResult with additional line results.
     * Useful for incremental processing scenarios.
     *
     * @param additionalResults line results to add to the current result
     * @return new immutable CsvProcessingResult with combined results
     * @throws NullPointerException if additionalResults is null
     */
    public CsvProcessingResult withAdditionalResults(Collection<LineResult> additionalResults) {
        Objects.requireNonNull(additionalResults, "Additional results cannot be null");

        Builder builder = new Builder(this.fileMetadata)
                .withLineResults(this.lineResults)
                .withLineResults(additionalResults)
                .withFileValidity(this.fileValid);

        return builder.build();
    }

    /**
     * Creates a filtered view containing only valid lines.
     * Useful for downstream processing of clean data.
     *
     * @return new CsvProcessingResult containing only valid lines
     */
    public CsvProcessingResult filterValidLines() {
        Builder builder = new Builder(this.fileMetadata)
                .withLineResults(getValidLines())
                .withFileValidity(true); // Since we filtered out invalid lines

        return builder.build();
    }

    // =========================================================================
    // VISITOR PATTERN: Enables external processing without exposing internals
    // =========================================================================

    /**
     * Accepts a visitor for processing this result.
     * Enables operations like serialization, reporting, etc. without modifying this class.
     *
     * @param visitor the visitor to process this result
     * @param <T> the return type of the visitor
     * @return the result of the visitor's processing
     * @throws NullPointerException if visitor is null
     */
    public <T> T accept(CsvProcessingResultVisitor<T> visitor) {
        Objects.requireNonNull(visitor, "Visitor cannot be null");
        return visitor.visit(this);
    }

    /**
     * Visitor interface for implementing operations on CsvProcessingResult.
     *
     * @param <T> the return type of the visit operation
     */
    public interface CsvProcessingResultVisitor<T> {
        /**
         * Processes a CsvProcessingResult instance.
         *
         * @param result the result to process
         * @return result of the processing operation
         */
        T visit(CsvProcessingResult result);
    }

    // =========================================================================
    // OBJECT CONTRACT METHODS: Ensure proper behavior in collections and debugging
    // =========================================================================

    /**
     * Compares this result with another object for equality.
     * Two results are equal if all their fields are equal.
     *
     * @param o the object to compare with
     * @return true if the objects are equal, false otherwise
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CsvProcessingResult)) return false;
        CsvProcessingResult that = (CsvProcessingResult) o;
        return fileValid == that.fileValid &&
                Objects.equals(fileMetadata, that.fileMetadata) &&
                Objects.equals(lineResults, that.lineResults);
    }

    /**
     * Returns a hash code based on all fields.
     *
     * @return hash code value
     */
    @Override
    public int hashCode() {
        return Objects.hash(fileMetadata, lineResults, fileValid);
    }

    /**
     * Returns a string representation suitable for debugging.
     *
     * @return string representation of the result
     */
    @Override
    public String toString() {
        return String.format(
                "CsvProcessingResult{file=%s, lines=%d, valid=%b, successRate=%.1f%%}",
                fileMetadata.getFileName(),
                getTotalLineCount(),
                fileValid,
                getSuccessRate() * 100
        );
    }
}
