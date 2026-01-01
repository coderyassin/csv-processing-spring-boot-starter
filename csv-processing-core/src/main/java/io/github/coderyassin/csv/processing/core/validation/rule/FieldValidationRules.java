package io.github.coderyassin.csv.processing.core.validation.rule;

import io.github.coderyassin.csv.processing.core.validation.scope.FieldValidator;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Rules for validating a specific field.
 */
public final class FieldValidationRules {
    private final String fieldName;
    private final boolean required;
    private final String pattern;
    private final int minLength;
    private final int maxLength;
    private final Set<String> allowedValues;
    private final Class<?> dataType;
    private final String format;
    private final Range<?> validRange;
    private final List<FieldValidator> customValidators;

    private FieldValidationRules(Builder builder) {
        this.fieldName = builder.fieldName;
        this.required = builder.required;
        this.pattern = builder.pattern;
        this.minLength = builder.minLength;
        this.maxLength = builder.maxLength;
        this.allowedValues = Collections.unmodifiableSet(new HashSet<>(builder.allowedValues));
        this.dataType = builder.dataType;
        this.format = builder.format;
        this.validRange = builder.validRange;
        this.customValidators = Collections.unmodifiableList(builder.customValidators);
    }

    public String getFieldName() {
        return fieldName;
    }

    public boolean isRequired() {
        return required;
    }

    public String getPattern() {
        return pattern;
    }

    public int getMinLength() {
        return minLength;
    }

    public int getMaxLength() {
        return maxLength;
    }

    public Set<String> getAllowedValues() {
        return allowedValues;
    }

    public Class<?> getDataType() {
        return dataType;
    }

    public String getFormat() {
        return format;
    }

    public Range<?> getValidRange() {
        return validRange;
    }

    public List<FieldValidator> getCustomValidators() {
        return customValidators;
    }

    public static Builder builder(String fieldName) {
        return new Builder(fieldName);
    }

    public static final class Builder {
        private String fieldName;
        private boolean required;
        private String pattern;
        private int minLength;
        private int maxLength;
        private Set<String> allowedValues;
        private Class<?> dataType;
        private String format;
        private Range<?> validRange;
        private List<FieldValidator> customValidators;

        private Builder() {}

        private Builder(String fieldName) {
            this.fieldName = fieldName;
        }

        public Builder required(boolean required) {
            this.required = required;
            return this;
        }

        public Builder pattern(String pattern) {
            this.pattern = pattern;
            return this;
        }

        public Builder minLength(int minLength) {
            this.minLength = minLength;
            return this;
        }

        public Builder maxLength(int maxLength) {
            this.maxLength = maxLength;
            return this;
        }

        public Builder allowedValues(Set<String> allowedValues) {
            this.allowedValues = allowedValues;
            return this;
        }

        public Builder dataType(Class<?> dataType) {
            this.dataType = dataType;
            return this;
        }

        public Builder format(String format) {
            this.format = format;
            return this;
        }

        public Builder validRange(Range<?> validRange) {
            this.validRange = validRange;
            return this;
        }

        public Builder customValidators(List<FieldValidator> customValidators) {
            this.customValidators = customValidators;
            return this;
        }
    }
}
