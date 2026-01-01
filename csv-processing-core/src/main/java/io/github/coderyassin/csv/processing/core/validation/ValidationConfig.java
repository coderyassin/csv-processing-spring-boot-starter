package io.github.coderyassin.csv.processing.core.validation;

import io.github.coderyassin.csv.processing.core.validation.rule.BusinessRuleConfig;
import io.github.coderyassin.csv.processing.core.validation.rule.FieldValidationRules;
import io.github.coderyassin.csv.processing.core.validation.scope.FieldValidator;

import java.util.*;
import java.util.function.Predicate;

/**
 * Configuration container for CSV validation rules and settings.
 * This immutable class centralizes all validation-related configuration,
 * following the Value Object pattern with a Builder for construction.
 *
 * Key Responsibilities:
 * 1. Defines validation behavior (fail-fast, thresholds, modes)
 * 2. Specifies field-level validation rules
 * 3. Configures business rules and constraints
 * 4. Provides validation strategy settings
 */
public final class ValidationConfig {

    // =========================================================================
    // IMMUTABLE FIELDS
    // =========================================================================

    private final ValidationMode validationMode;
    private final HeaderValidation headerValidation;
    private final boolean failFast;
    private final int maxErrors;
    private final int maxWarnings;
    private final double errorThreshold; // 0.0 to 1.0
    private final Set<String> requiredFields;
    private final Set<String> optionalFields;
    private final Map<String, FieldValidationRules> fieldRules;
    private final List<BusinessRuleConfig> businessRules;
    private final Map<String, Object> customSettings;
    private final boolean skipEmptyLines;
    private final boolean trimWhitespace;
    private final boolean normalizeText;
    private final String encodingValidation;
    private final int samplingRate; // 1 = validate all, 10 = validate every 10th line

    // =========================================================================
    // CONSTRUCTOR & BUILDER
    // =========================================================================

    /**
     * Private constructor. Use Builder for instance creation.
     */
    private ValidationConfig(Builder builder) {
        this.validationMode = builder.validationMode;
        this.headerValidation = builder.headerValidation;
        this.failFast = builder.failFast;
        this.maxErrors = builder.maxErrors;
        this.maxWarnings = builder.maxWarnings;
        this.errorThreshold = builder.errorThreshold;
        this.requiredFields = Collections.unmodifiableSet(
                new HashSet<>(builder.requiredFields));
        this.optionalFields = Collections.unmodifiableSet(
                new HashSet<>(builder.optionalFields));
        this.fieldRules = Collections.unmodifiableMap(
                new HashMap<>(builder.fieldRules));
        this.businessRules = Collections.unmodifiableList(
                builder.businessRules);
        this.customSettings = Collections.unmodifiableMap(
                new HashMap<>(builder.customSettings));
        this.skipEmptyLines = builder.skipEmptyLines;
        this.trimWhitespace = builder.trimWhitespace;
        this.normalizeText = builder.normalizeText;
        this.encodingValidation = builder.encodingValidation;
        this.samplingRate = builder.samplingRate;

        validateConfiguration();
    }

    /**
     * Validates the configuration consistency.
     *
     * @throws IllegalStateException if configuration is inconsistent
     */
    private void validateConfiguration() {
        if (maxErrors < 0) {
            throw new IllegalStateException("maxErrors cannot be negative");
        }
        if (maxWarnings < 0) {
            throw new IllegalStateException("maxWarnings cannot be negative");
        }
        if (errorThreshold < 0.0 || errorThreshold > 1.0) {
            throw new IllegalStateException("errorThreshold must be between 0.0 and 1.0");
        }
        if (samplingRate < 1) {
            throw new IllegalStateException("samplingRate must be at least 1");
        }

        // Ensure required fields have validation rules if specified
        for (String requiredField : requiredFields) {
            if (fieldRules.containsKey(requiredField)) {
                FieldValidationRules rules = fieldRules.get(requiredField);
                if (!rules.isRequired()) {
                    throw new IllegalStateException(
                            String.format("Field '%s' is in requiredFields but its rules mark it as optional",
                                    requiredField));
                }
            }
        }

        // Validate business rules
        for (BusinessRuleConfig rule : businessRules) {
            if (rule.getName() == null || rule.getName().trim().isEmpty()) {
                throw new IllegalStateException("Business rule must have a name");
            }
        }
    }

    /**
     * Creates a new Builder instance.
     *
     * @return a new Builder
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Creates a default configuration suitable for most use cases.
     *
     * @return a default ValidationConfig
     */
    public static ValidationConfig defaults() {
        return builder().build();
    }

    /**
     * Creates a strict validation configuration (fail on first error).
     *
     * @return a strict ValidationConfig
     */
    public static ValidationConfig strict() {
        return builder()
                .withValidationMode(ValidationMode.STRICT)
                .withFailFast(true)
                .withMaxErrors(1)
                .build();
    }

    /**
     * Creates a lenient validation configuration (collect all errors).
     *
     * @return a lenient ValidationConfig
     */
    public static ValidationConfig lenient() {
        return builder()
                .withValidationMode(ValidationMode.LENIENT)
                .withFailFast(false)
                .withMaxErrors(Integer.MAX_VALUE)
                .build();
    }

    // =========================================================================
    // BUILDER CLASS
    // =========================================================================

    /**
     * Builder for ValidationConfig following the Fluent Interface pattern.
     */
    public static final class Builder {
        private ValidationMode validationMode = ValidationMode.STRICT;
        private HeaderValidation headerValidation = HeaderValidation.EXISTS;
        private boolean failFast = true;
        private int maxErrors = 100;
        private int maxWarnings = 1000;
        private double errorThreshold = 0.1; // 10% error threshold
        private Set<String> requiredFields = new HashSet<>();
        private Set<String> optionalFields = new HashSet<>();
        private Map<String, FieldValidationRules> fieldRules = new HashMap<>();
        private List<BusinessRuleConfig> businessRules = List.of();
        private Map<String, Object> customSettings = new HashMap<>();
        private boolean skipEmptyLines = true;
        private boolean trimWhitespace = true;
        private boolean normalizeText = false;
        private String encodingValidation = "UTF-8";
        private int samplingRate = 1;

        private Builder() {
            // Private constructor
        }

        public Builder withValidationMode(ValidationMode validationMode) {
            this.validationMode = validationMode;
            return this;
        }

        public Builder withHeaderValidation(HeaderValidation headerValidation) {
            this.headerValidation = headerValidation;
            return this;
        }

        public Builder withFailFast(boolean failFast) {
            this.failFast = failFast;
            return this;
        }

        public Builder withMaxErrors(int maxErrors) {
            this.maxErrors = maxErrors;
            return this;
        }

        public Builder withMaxWarnings(int maxWarnings) {
            this.maxWarnings = maxWarnings;
            return this;
        }

        public Builder withErrorThreshold(double errorThreshold) {
            this.errorThreshold = errorThreshold;
            return this;
        }

        public Builder withRequiredFields(Set<String> requiredFields) {
            this.requiredFields = new HashSet<>(requiredFields);
            return this;
        }

        public Builder addRequiredField(String field) {
            this.requiredFields.add(field);
            return this;
        }

        public Builder withOptionalFields(Set<String> optionalFields) {
            this.optionalFields = new HashSet<>(optionalFields);
            return this;
        }

        public Builder addOptionalField(String field) {
            this.optionalFields.add(field);
            return this;
        }

        public Builder withFieldRules(Map<String, FieldValidationRules> fieldRules) {
            this.fieldRules = new HashMap<>(fieldRules);
            return this;
        }

        public Builder addFieldRule(String fieldName, FieldValidationRules rules) {
            this.fieldRules.put(fieldName, rules);
            return this;
        }

        public Builder withBusinessRules(List<BusinessRuleConfig> businessRules) {
            this.businessRules = businessRules;
            return this;
        }

        public Builder addBusinessRule(BusinessRuleConfig rule) {
            // Create mutable copy if current list is immutable
            if (!(this.businessRules instanceof java.util.ArrayList)) {
                this.businessRules = new java.util.ArrayList<>(this.businessRules);
            }
            this.businessRules.add(rule);
            return this;
        }

        public Builder withCustomSettings(Map<String, Object> customSettings) {
            this.customSettings = new HashMap<>(customSettings);
            return this;
        }

        public Builder addCustomSetting(String key, Object value) {
            this.customSettings.put(key, value);
            return this;
        }

        public Builder withSkipEmptyLines(boolean skipEmptyLines) {
            this.skipEmptyLines = skipEmptyLines;
            return this;
        }

        public Builder withTrimWhitespace(boolean trimWhitespace) {
            this.trimWhitespace = trimWhitespace;
            return this;
        }

        public Builder withNormalizeText(boolean normalizeText) {
            this.normalizeText = normalizeText;
            return this;
        }

        public Builder withEncodingValidation(String encodingValidation) {
            this.encodingValidation = encodingValidation;
            return this;
        }

        public Builder withSamplingRate(int samplingRate) {
            this.samplingRate = samplingRate;
            return this;
        }

        /**
         * Builds the ValidationConfig instance.
         *
         * @return a new ValidationConfig
         */
        public ValidationConfig build() {
            return new ValidationConfig(this);
        }
    }

    // =========================================================================
    // ACCESSOR METHODS
    // =========================================================================

    public ValidationMode getValidationMode() {
        return validationMode;
    }

    public HeaderValidation getHeaderValidation() {
        return headerValidation;
    }

    public boolean isFailFast() {
        return failFast;
    }

    public int getMaxErrors() {
        return maxErrors;
    }

    public int getMaxWarnings() {
        return maxWarnings;
    }

    public double getErrorThreshold() {
        return errorThreshold;
    }

    public Set<String> getRequiredFields() {
        return requiredFields;
    }

    public Set<String> getOptionalFields() {
        return optionalFields;
    }

    public Map<String, FieldValidationRules> getFieldRules() {
        return fieldRules;
    }

    public List<BusinessRuleConfig> getBusinessRules() {
        return businessRules;
    }

    public Map<String, Object> getCustomSettings() {
        return customSettings;
    }

    public boolean isSkipEmptyLines() {
        return skipEmptyLines;
    }

    public boolean isTrimWhitespace() {
        return trimWhitespace;
    }

    public boolean isNormalizeText() {
        return normalizeText;
    }

    public String getEncodingValidation() {
        return encodingValidation;
    }

    public int getSamplingRate() {
        return samplingRate;
    }

    // =========================================================================
    // UTILITY METHODS
    // =========================================================================

    /**
     * Gets validation rules for a specific field.
     *
     * @param fieldName the field name
     * @return Optional containing the field rules if they exist
     */
    public Optional<FieldValidationRules> getFieldRules(String fieldName) {
        return Optional.ofNullable(fieldRules.get(fieldName));
    }

    /**
     * Checks if a field is marked as required.
     *
     * @param fieldName the field name
     * @return true if the field is required
     */
    public boolean isFieldRequired(String fieldName) {
        return requiredFields.contains(fieldName) ||
                (fieldRules.containsKey(fieldName) && fieldRules.get(fieldName).isRequired());
    }

    /**
     * Gets a custom setting with type safety.
     *
     * @param key the setting key
     * @param type the expected type
     * @return Optional containing the setting value
     */
    public <T> Optional<T> getCustomSetting(String key, Class<T> type) {
        Object value = customSettings.get(key);
        if (value != null && type.isInstance(value)) {
            return Optional.of(type.cast(value));
        }
        return Optional.empty();
    }

    /**
     * Creates a new ValidationConfig with additional field rules.
     *
     * @param additionalRules additional field rules
     * @return a new ValidationConfig with merged rules
     */
    public ValidationConfig withAdditionalFieldRules(Map<String, FieldValidationRules> additionalRules) {
        Map<String, FieldValidationRules> mergedRules = new HashMap<>(fieldRules);
        mergedRules.putAll(additionalRules);

        return ValidationConfig.builder()
                .withValidationMode(validationMode)
                .withHeaderValidation(headerValidation)
                .withFailFast(failFast)
                .withMaxErrors(maxErrors)
                .withMaxWarnings(maxWarnings)
                .withErrorThreshold(errorThreshold)
                .withRequiredFields(requiredFields)
                .withOptionalFields(optionalFields)
                .withFieldRules(mergedRules)
                .withBusinessRules(businessRules)
                .withCustomSettings(customSettings)
                .withSkipEmptyLines(skipEmptyLines)
                .withTrimWhitespace(trimWhitespace)
                .withNormalizeText(normalizeText)
                .withEncodingValidation(encodingValidation)
                .withSamplingRate(samplingRate)
                .build();
    }

    /**
     * Creates a new ValidationConfig with different validation mode.
     *
     * @param newMode the new validation mode
     * @return a new ValidationConfig with updated mode
     */
    public ValidationConfig withValidationMode(ValidationMode newMode) {
        return ValidationConfig.builder()
                .withValidationMode(newMode)
                .withHeaderValidation(headerValidation)
                .withFailFast(failFast)
                .withMaxErrors(maxErrors)
                .withMaxWarnings(maxWarnings)
                .withErrorThreshold(errorThreshold)
                .withRequiredFields(requiredFields)
                .withOptionalFields(optionalFields)
                .withFieldRules(fieldRules)
                .withBusinessRules(businessRules)
                .withCustomSettings(customSettings)
                .withSkipEmptyLines(skipEmptyLines)
                .withTrimWhitespace(trimWhitespace)
                .withNormalizeText(normalizeText)
                .withEncodingValidation(encodingValidation)
                .withSamplingRate(samplingRate)
                .build();
    }

    /**
     * Determines if a line should be validated based on sampling rate.
     *
     * @param lineNumber the line number (1-indexed)
     * @return true if the line should be validated
     */
    public boolean shouldValidateLine(int lineNumber) {
        if (samplingRate <= 1) {
            return true;
        }
        return lineNumber % samplingRate == 1; // Validate first line and then every samplingRate-th line
    }

    /**
     * Checks if error threshold is exceeded based on error count and total lines.
     *
     * @param errorCount number of errors
     * @param totalLines total lines processed
     * @return true if error threshold is exceeded
     */
    public boolean isErrorThresholdExceeded(int errorCount, int totalLines) {
        if (totalLines == 0) {
            return false;
        }
        double errorRate = (double) errorCount / totalLines;
        return errorRate > errorThreshold;
    }

    // =========================================================================
    // OBJECT CONTRACT METHODS
    // =========================================================================

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ValidationConfig)) return false;
        ValidationConfig that = (ValidationConfig) o;
        return failFast == that.failFast &&
                maxErrors == that.maxErrors &&
                maxWarnings == that.maxWarnings &&
                Double.compare(that.errorThreshold, errorThreshold) == 0 &&
                skipEmptyLines == that.skipEmptyLines &&
                trimWhitespace == that.trimWhitespace &&
                normalizeText == that.normalizeText &&
                samplingRate == that.samplingRate &&
                validationMode == that.validationMode &&
                headerValidation == that.headerValidation &&
                Objects.equals(requiredFields, that.requiredFields) &&
                Objects.equals(optionalFields, that.optionalFields) &&
                Objects.equals(fieldRules, that.fieldRules) &&
                Objects.equals(businessRules, that.businessRules) &&
                Objects.equals(customSettings, that.customSettings) &&
                Objects.equals(encodingValidation, that.encodingValidation);
    }

    @Override
    public int hashCode() {
        return Objects.hash(validationMode, headerValidation, failFast, maxErrors,
                maxWarnings, errorThreshold, requiredFields, optionalFields,
                fieldRules, businessRules, customSettings, skipEmptyLines,
                trimWhitespace, normalizeText, encodingValidation, samplingRate);
    }

    @Override
    public String toString() {
        return String.format(
                "ValidationConfig{mode=%s, failFast=%s, maxErrors=%d, requiredFields=%d, fieldRules=%d}",
                validationMode, failFast, maxErrors, requiredFields.size(), fieldRules.size()
        );
    }
}


