package io.github.coderyassin.csv.processing.core.context;

import io.github.coderyassin.csv.processing.core.config.CsvParserConfig;
import io.github.coderyassin.csv.processing.core.processor.CsvProcessingRequest;
import io.github.coderyassin.csv.processing.core.validation.ValidationConfig;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.Reader;
import java.nio.charset.Charset;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Provides contextual information and shared state during CSV validation.
 * This immutable (except for stateful accumulators) context object follows the
 * Context Object pattern and serves multiple purposes:
 *
 * 1. **Data Carrier**: Holds all necessary information for validation decisions
 * 2. **State Management**: Manages validation state across different validators
 * 3. **Resource Access**: Provides controlled access to CSV content
 * 4. **Configuration Hub**: Centralizes all configuration settings
 * 5. **Performance Optimization**: Caches expensive computations
 *
 * Thread Safety Considerations:
 * - All configuration data is immutable
 * - Shared accumulators use atomic operations
 * - CSV file access is synchronized when needed
 */
public final class CsvValidationContext {

    // =========================================================================
    // IMMUTABLE FIELDS (thread-safe by immutability)
    // =========================================================================

    private final CsvProcessingRequest request;
    private final ValidationConfig validationConfig;
    private final CsvParserConfig parserConfig;
    private final List<String> headers;
    private final Map<String, Object> customProperties;
    private final Path csvFilePath;
    private final Charset charset;
    private final Reader csvReader; // May be null for performance reasons

    // =========================================================================
    // MUTABLE STATE (thread-safe via atomic operations)
    // =========================================================================

    private final AtomicInteger currentLineNumber;
    private final AtomicInteger processedLineCount;
    private final AtomicInteger errorCount;
    private final Map<String, Object> computedCache;
    private final Map<String, Object> validationState;

    // =========================================================================
    // CONSTRUCTOR & BUILDER (private to enforce controlled creation)
    // =========================================================================

    /**
     * Private constructor. Use Builder pattern for instance creation.
     */
    private CsvValidationContext(Builder builder) {
        this.request = Objects.requireNonNull(builder.request, "Request cannot be null");
        this.validationConfig = Objects.requireNonNull(builder.validationConfig, "Validation config cannot be null");
        this.parserConfig = Objects.requireNonNull(builder.parserConfig, "Parser config cannot be null");
        this.headers = Collections.unmodifiableList(builder.headers != null ? builder.headers : List.of());
        this.customProperties = Collections.unmodifiableMap(
                builder.customProperties != null ? builder.customProperties : Map.of());
        this.csvFilePath = builder.csvFilePath;
        this.charset = builder.charset != null ? builder.charset : Charset.defaultCharset();
        this.csvReader = builder.csvReader;

        // Initialize mutable state with default values
        this.currentLineNumber = new AtomicInteger(builder.initialLineNumber);
        this.processedLineCount = new AtomicInteger(builder.initialProcessedCount);
        this.errorCount = new AtomicInteger(builder.initialErrorCount);
        this.computedCache = new ConcurrentHashMap<>();
        this.validationState = new ConcurrentHashMap<>();
    }

    /**
     * Creates a new Builder instance for constructing CsvValidationContext.
     *
     * @return a new Builder instance
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Builder for CsvValidationContext following the Fluent Interface pattern.
     * Ensures required fields are set and provides sensible defaults.
     */
    public static final class Builder {
        private CsvProcessingRequest request;
        private ValidationConfig validationConfig;
        private CsvParserConfig parserConfig;
        private List<String> headers;
        private Map<String, Object> customProperties;
        private Path csvFilePath;
        private Charset charset;
        private Reader csvReader;
        private int initialLineNumber = 0;
        private int initialProcessedCount = 0;
        private int initialErrorCount = 0;

        private Builder() {
            // Private constructor
        }

        public Builder withRequest(CsvProcessingRequest request) {
            this.request = request;
            return this;
        }

        public Builder withValidationConfig(ValidationConfig validationConfig) {
            this.validationConfig = validationConfig;
            return this;
        }

        public Builder withParserConfig(CsvParserConfig parserConfig) {
            this.parserConfig = parserConfig;
            return this;
        }

        public Builder withHeaders(List<String> headers) {
            this.headers = headers;
            return this;
        }

        public Builder withCustomProperties(Map<String, Object> customProperties) {
            this.customProperties = customProperties;
            return this;
        }

        public Builder withCsvFilePath(Path csvFilePath) {
            this.csvFilePath = csvFilePath;
            return this;
        }

        public Builder withCharset(Charset charset) {
            this.charset = charset;
            return this;
        }

        public Builder withCsvReader(Reader csvReader) {
            this.csvReader = csvReader;
            return this;
        }

        public Builder withInitialLineNumber(int lineNumber) {
            this.initialLineNumber = lineNumber;
            return this;
        }

        public Builder withInitialProcessedCount(int count) {
            this.initialProcessedCount = count;
            return this;
        }

        public Builder withInitialErrorCount(int count) {
            this.initialErrorCount = count;
            return this;
        }

        /**
         * Builds and returns a new CsvValidationContext instance.
         * Validates that all required fields are set.
         *
         * @return a new immutable CsvValidationContext
         * @throws IllegalStateException if required fields are missing
         */
        public CsvValidationContext build() {
            if (request == null) {
                throw new IllegalStateException("CsvProcessingRequest is required");
            }
            if (validationConfig == null) {
                throw new IllegalStateException("ValidationConfig is required");
            }
            if (parserConfig == null) {
                throw new IllegalStateException("CsvParserConfig is required");
            }
            return new CsvValidationContext(this);
        }
    }

    // =========================================================================
    // CORE ACCESSOR METHODS (immutable data)
    // =========================================================================

    /**
     * Returns the original CSV processing request containing user requirements.
     *
     * @return the processing request (never null)
     */
    public CsvProcessingRequest getRequest() {
        return request;
    }

    /**
     * Returns the validation configuration containing rules and thresholds.
     *
     * @return validation configuration (never null)
     */
    public ValidationConfig getValidationConfig() {
        return validationConfig;
    }

    /**
     * Returns the CSV parser configuration (delimiter, quote character, etc.).
     *
     * @return parser configuration (never null)
     */
    public CsvParserConfig getParserConfig() {
        return parserConfig;
    }

    /**
     * Returns the CSV file headers if available.
     *
     * @return immutable list of headers (empty if not available)
     */
    public List<String> getHeaders() {
        return headers;
    }

    /**
     * Returns the CSV file path if the CSV is file-based.
     *
     * @return Optional containing the file path if available
     */
    public Optional<Path> getCsvFilePath() {
        return Optional.ofNullable(csvFilePath);
    }

    /**
     * Returns the charset used for reading the CSV file.
     *
     * @return the charset (default is system charset)
     */
    public Charset getCharset() {
        return charset;
    }

    // =========================================================================
    // STATE MANAGEMENT METHODS (thread-safe mutable state)
    // =========================================================================

    /**
     * Returns the current line number being processed (1-indexed).
     * Returns 0 when performing file-level validation before line processing.
     *
     * @return current line number
     */
    public int getCurrentLineNumber() {
        return currentLineNumber.get();
    }

    /**
     * Updates the current line number.
     * Typically called by the CSV processor when moving to the next line.
     *
     * @param lineNumber the new line number (must be >= 0)
     * @throws IllegalArgumentException if lineNumber is negative
     */
    public void setCurrentLineNumber(int lineNumber) {
        if (lineNumber < 0) {
            throw new IllegalArgumentException("Line number cannot be negative");
        }
        currentLineNumber.set(lineNumber);
    }

    /**
     * Increments the current line number by 1.
     * Returns the new line number.
     *
     * @return the incremented line number
     */
    public int incrementLineNumber() {
        return currentLineNumber.incrementAndGet();
    }

    /**
     * Returns the total number of lines processed so far.
     *
     * @return count of processed lines
     */
    public int getProcessedLineCount() {
        return processedLineCount.get();
    }

    /**
     * Increments the processed line count by 1.
     *
     * @return the new processed line count
     */
    public int incrementProcessedLineCount() {
        return processedLineCount.incrementAndGet();
    }

    /**
     * Returns the total number of validation errors encountered so far.
     *
     * @return error count
     */
    public int getErrorCount() {
        return errorCount.get();
    }

    /**
     * Increments the error count by the specified amount.
     *
     * @param increment number of errors to add (must be >= 0)
     * @return the new error count
     * @throws IllegalArgumentException if increment is negative
     */
    public int incrementErrorCount(int increment) {
        if (increment < 0) {
            throw new IllegalArgumentException("Increment cannot be negative");
        }
        return errorCount.addAndGet(increment);
    }

    /**
     * Checks if the error threshold has been reached based on validation config.
     *
     * @return true if further validation should stop due to too many errors
     */
    public boolean isErrorThresholdReached() {
        int maxErrors = validationConfig.getMaxErrors();
        return maxErrors > 0 && getErrorCount() >= maxErrors;
    }

    // =========================================================================
    // CUSTOM PROPERTIES & STATE MANAGEMENT
    // =========================================================================

    /**
     * Returns an immutable view of all custom properties.
     * Custom properties allow validators to share data and state.
     *
     * @return immutable map of custom properties
     */
    public Map<String, Object> getCustomProperties() {
        return customProperties;
    }

    /**
     * Retrieves a custom property by key with type safety.
     *
     * @param key the property key
     * @param type the expected type of the property
     * @return Optional containing the property if found and of correct type
     */
    public <T> Optional<T> getCustomProperty(String key, Class<T> type) {
        Object value = customProperties.get(key);
        if (value != null && type.isInstance(value)) {
            return Optional.of(type.cast(value));
        }
        return Optional.empty();
    }

    /**
     * Stores a value in the validation state map.
     * This is a thread-safe mutable map for validators to share state.
     *
     * @param key the state key
     * @param value the value to store
     */
    public void putValidationState(String key, Object value) {
        validationState.put(key, value);
    }

    /**
     * Retrieves a value from the validation state map.
     *
     * @param key the state key
     * @return Optional containing the value if found
     */
    public Optional<Object> getValidationState(String key) {
        return Optional.ofNullable(validationState.get(key));
    }

    /**
     * Retrieves a value from the validation state map with type safety.
     *
     * @param key the state key
     * @param type the expected type
     * @return Optional containing the typed value if found
     */
    public <T> Optional<T> getValidationState(String key, Class<T> type) {
        Object value = validationState.get(key);
        if (value != null && type.isInstance(value)) {
            return Optional.of(type.cast(value));
        }
        return Optional.empty();
    }

    // =========================================================================
    // CACHING & PERFORMANCE OPTIMIZATION
    // =========================================================================

    /**
     * Computes and caches a value for the given key.
     * If the value is already cached, returns it without recomputing.
     *
     * @param key the cache key
     * @param supplier the function to compute the value if not cached
     * @return the cached or computed value
     */
    @SuppressWarnings("unchecked")
    public <T> T computeIfAbsent(String key, java.util.function.Supplier<T> supplier) {
        return (T) computedCache.computeIfAbsent(key, k -> supplier.get());
    }

    /**
     * Clears the computation cache.
     * Useful when starting validation of a new file or section.
     */
    public void clearCache() {
        computedCache.clear();
    }

    /**
     * Clears a specific entry from the computation cache.
     *
     * @param key the cache key to remove
     */
    public void clearCacheEntry(String key) {
        computedCache.remove(key);
    }

    // =========================================================================
    // CSV CONTENT ACCESS METHODS
    // =========================================================================

    /**
     * Returns a Reader for accessing CSV content.
     * Important: Callers must close the reader when done.
     *
     * @return a new Reader instance for the CSV content
     * @throws IOException if the reader cannot be created
     * @throws IllegalStateException if CSV content is not accessible
     */
    public Reader getContentReader() throws IOException {
        if (csvReader != null) {
            // Reset if possible, otherwise return as-is
            if (csvReader.markSupported()) {
                csvReader.reset();
            }
            return csvReader;
        }

        if (csvFilePath != null) {
            return java.nio.file.Files.newBufferedReader(csvFilePath, charset);
        }

        throw new IllegalStateException(
                "CSV content not accessible. No reader or file path available.");
    }

    /**
     * Returns a buffered reader for line-by-line reading.
     * Wraps the content reader with buffering and ensures mark/reset support.
     *
     * @return a BufferedReader for the CSV content
     * @throws IOException if the reader cannot be created
     */
    public BufferedReader getBufferedContentReader() throws IOException {
        Reader reader = getContentReader();
        if (reader instanceof BufferedReader) {
            return (BufferedReader) reader;
        }
        return new BufferedReader(reader);
    }

    /**
     * Reads a specific line from the CSV file (1-indexed).
     * Expensive operation - use sparingly.
     *
     * @param lineNumber the line number to read
     * @return Optional containing the line content if found
     * @throws IOException if there's an error reading the file
     */
    public Optional<String> readLine(int lineNumber) throws IOException {
        if (lineNumber < 1) {
            throw new IllegalArgumentException("Line number must be positive");
        }

        try (BufferedReader reader = getBufferedContentReader()) {
            String line;
            int currentLine = 0;
            while ((line = reader.readLine()) != null) {
                currentLine++;
                if (currentLine == lineNumber) {
                    return Optional.of(line);
                }
            }
        }
        return Optional.empty();
    }

    // =========================================================================
    // CONTEXT CREATION METHODS (immutable transformations)
    // =========================================================================

    /**
     * Creates a new context for a specific line number.
     * Returns a new context with the same configuration but different line state.
     *
     * @param lineNumber the line number for the new context
     * @return a new CsvValidationContext instance
     */
    public CsvValidationContext forLine(int lineNumber) {
        return CsvValidationContext.builder()
                .withRequest(request)
                .withValidationConfig(validationConfig)
                .withParserConfig(parserConfig)
                .withHeaders(headers)
                .withCustomProperties(customProperties)
                .withCsvFilePath(csvFilePath)
                .withCharset(charset)
                .withCsvReader(csvReader) // Note: reader state may not be resetable
                .withInitialLineNumber(lineNumber)
                .withInitialProcessedCount(processedLineCount.get())
                .withInitialErrorCount(errorCount.get())
                .build();
    }

    /**
     * Creates a new context with additional custom properties.
     * Useful for passing data to specific validators.
     *
     * @param additionalProperties properties to add
     * @return a new CsvValidationContext instance
     */
    public CsvValidationContext withAdditionalProperties(Map<String, Object> additionalProperties) {
        Map<String, Object> mergedProperties = new java.util.HashMap<>(customProperties);
        mergedProperties.putAll(additionalProperties);

        return CsvValidationContext.builder()
                .withRequest(request)
                .withValidationConfig(validationConfig)
                .withParserConfig(parserConfig)
                .withHeaders(headers)
                .withCustomProperties(mergedProperties)
                .withCsvFilePath(csvFilePath)
                .withCharset(charset)
                .withCsvReader(csvReader)
                .withInitialLineNumber(currentLineNumber.get())
                .withInitialProcessedCount(processedLineCount.get())
                .withInitialErrorCount(errorCount.get())
                .build();
    }

    // =========================================================================
    // UTILITY METHODS
    // =========================================================================

    /**
     * Checks if the context has CSV headers available.
     *
     * @return true if headers are present and non-empty
     */
    public boolean hasHeaders() {
        return headers != null && !headers.isEmpty();
    }

    /**
     * Gets the index of a header (0-indexed).
     *
     * @param headerName the header name to find
     * @return Optional containing the index if found
     */
    public Optional<Integer> getHeaderIndex(String headerName) {
        if (hasHeaders()) {
            int index = headers.indexOf(headerName);
            if (index >= 0) {
                return Optional.of(index);
            }
        }
        return Optional.empty();
    }

    /**
     * Checks if a header exists in the CSV.
     *
     * @param headerName the header name to check
     * @return true if the header exists
     */
    public boolean hasHeader(String headerName) {
        return hasHeaders() && headers.contains(headerName);
    }

    /**
     * Resets the mutable state to initial values.
     * Useful for reusing a context for multiple validations.
     */
    public void resetState() {
        currentLineNumber.set(0);
        processedLineCount.set(0);
        errorCount.set(0);
        validationState.clear();
        computedCache.clear();
    }

    // =========================================================================
    // OBJECT CONTRACT METHODS
    // =========================================================================

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CsvValidationContext)) return false;
        CsvValidationContext that = (CsvValidationContext) o;
        return Objects.equals(request, that.request) &&
                Objects.equals(validationConfig, that.validationConfig) &&
                Objects.equals(parserConfig, that.parserConfig) &&
                Objects.equals(headers, that.headers) &&
                Objects.equals(customProperties, that.customProperties) &&
                Objects.equals(csvFilePath, that.csvFilePath) &&
                Objects.equals(charset, that.charset);
        // Note: mutable state is not included in equality check
    }

    @Override
    public int hashCode() {
        return Objects.hash(request, validationConfig, parserConfig, headers,
                customProperties, csvFilePath, charset);
    }

    @Override
    public String toString() {
        return String.format(
                "CsvValidationContext{headers=%d, line=%d, errors=%d}",
                headers.size(),
                currentLineNumber.get(),
                errorCount.get()
        );
    }
}
