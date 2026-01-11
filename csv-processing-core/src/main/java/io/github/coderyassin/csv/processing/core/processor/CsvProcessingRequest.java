package io.github.coderyassin.csv.processing.core.processor;

import io.github.coderyassin.csv.processing.core.model.CsvFormat;
import io.github.coderyassin.csv.processing.core.validation.rule.ValidationRuleSet;

import java.io.InputStream;
import java.util.Objects;

/**
 * Represents an immutable CSV processing request.
 * This class encapsulates all the parameters needed to process a CSV file.
 *
 * @author Yascode
 * @version 1.0
 */
public final class CsvProcessingRequest<T> {

    private final InputStream csvInputStream;
    private final CsvFormat csvFormat;
    private final CsvFormatSettings<T> formatSettings;
    private final ValidationRuleSet validationRuleSet;

    private CsvProcessingRequest(Builder builder) {
        this.csvInputStream = Objects.requireNonNull(builder.csvInputStream, "csvInputStream cannot be null");
        this.csvFormat = Objects.requireNonNull(builder.csvFormat, "csvFormat cannot be null");
        this.formatSettings = Objects.requireNonNull(builder.formatSettings, "formatSettings cannot be null");
        this.validationRuleSet = builder.validationRuleSet;
    }

    public InputStream getCsvInputStream() {
        return csvInputStream;
    }

    public CsvFormat getCsvFormat() {
        return csvFormat;
    }

    public CsvFormatSettings<T> getFormatSettings() {
        return formatSettings;
    }

    public ValidationRuleSet getValidationRuleSet() {
        return validationRuleSet;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CsvProcessingRequest that = (CsvProcessingRequest) o;
        return Objects.equals(csvInputStream, that.csvInputStream) &&
                Objects.equals(csvFormat, that.csvFormat) &&
                Objects.equals(validationRuleSet, that.validationRuleSet);
    }

    @Override
    public int hashCode() {
        return Objects.hash(csvInputStream, csvFormat, validationRuleSet);
    }

    @Override
    public String toString() {
        return "CsvProcessingRequest{" +
                "csvFormat=" + csvFormat +
                ", validationRuleSet=" + validationRuleSet +
                ", hasInputStream=" + (csvInputStream != null) +
                '}';
    }

    /**
     * Create a builder to construct a CsvProcessingRequest instance.
     *
     * @return a new builder
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Builder for CsvProcessingRequest following the Builder pattern.
     */
    public static final class Builder<T> {
        private InputStream csvInputStream;
        private CsvFormat csvFormat;
        private CsvFormatSettings<T> formatSettings;
        private ValidationRuleSet validationRuleSet;

        private Builder() {}

        /**
         * Defines the CSV input stream.
         *
         * @param csvInputStream the input stream (required)
         * @return this builder for chaining
         */
        public Builder csvInputStream(InputStream csvInputStream) {
            this.csvInputStream = csvInputStream;
            return this;
        }

        /**
         * Defines the CSV format.
         *
         * @param csvFormat CSV format (required)
         * @return this builder for chaining
         */
        public Builder csvFormat(CsvFormat csvFormat) {
            this.csvFormat = csvFormat;
            return this;
        }

        /**
         * Defines the set of validation rules.
         *
         * @param validationRuleSet the set of rules (optional)
         * @return this builder for chaining
         */
        public Builder validationRuleSet(ValidationRuleSet validationRuleSet) {
            this.validationRuleSet = validationRuleSet;
            return this;
        }

        public Builder validationRuleSet(CsvFormatSettings<T> formatSettings) {
            this.formatSettings = formatSettings;
            return this;
        }

        /**
         * Constructs the CsvProcessingRequest instance.
         *
         * @return a new immutable instance
         * @throws NullPointerException if csvInputStream or csvFormat are null
         */
        public CsvProcessingRequest build() {
            return new CsvProcessingRequest(this);
        }
    }
}
