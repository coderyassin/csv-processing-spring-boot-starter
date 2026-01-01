package io.github.coderyassin.csv.processing.core.model;

import io.github.coderyassin.csv.processing.core.validation.ValidationResult;

import java.util.*;
import java.util.stream.Collectors;

public final class LineResult {

    private final int lineNumber;
    private final Map<String, String> parsedValues;
    private final List<ValidationResult> fieldResults;
    private final boolean valid;

    private LineResult(Builder builder) {
        this.lineNumber = builder.lineNumber;
        this.parsedValues = Map.copyOf(builder.parsedValues);
        this.fieldResults = List.copyOf(builder.fieldResults);
        this.valid = builder.valid;
    }

    public static class Builder {
        private final int lineNumber;
        private Map<String, String> parsedValues = new HashMap<>();
        private List<ValidationResult> fieldResults = new ArrayList<>();
        private boolean valid = true;

        public Builder(int lineNumber) {
            this.lineNumber = lineNumber;
        }

        public Builder withParsedValue(String key, String value) {
            this.parsedValues.put(key, value);
            return this;
        }

        public Builder withParsedValues(Map<String, String> values) {
            this.parsedValues.putAll(values);
            return this;
        }

        public Builder withValidationResult(ValidationResult result) {
            this.fieldResults.add(result);
            this.valid = this.valid && result.isValid();
            return this;
        }

        public Builder withValidationResults(Collection<ValidationResult> results) {
            this.fieldResults.addAll(results);
            this.valid = this.valid && results.stream().allMatch(ValidationResult::isValid);
            return this;
        }

        public Builder withValidity(boolean valid) {
            this.valid = valid;
            return this;
        }

        public LineResult build() {
            return new LineResult(this);
        }
    }

    public int getLineNumber() {
        return lineNumber;
    }

    public Map<String, String> getParsedValues() {
        return Collections.unmodifiableMap(parsedValues);
    }

    public List<ValidationResult> getFieldResults() {
        return Collections.unmodifiableList(fieldResults);
    }

    public boolean isValid() {
        return valid;
    }

    public Optional<String> getParsedValue(String key) {
        return Optional.ofNullable(parsedValues.get(key));
    }

    public boolean hasValidationErrors() {
        return fieldResults.stream().anyMatch(r -> !r.isValid());
    }

    public List<ValidationResult> getErrorResults() {
        return fieldResults.stream()
                .filter(r -> !r.isValid())
                .collect(Collectors.toList());
    }

    public Map<String, List<String>> getErrorsByField() {
        return fieldResults.stream()
                .filter(r -> !r.isValid())
                .collect(Collectors.groupingBy(
                        ValidationResult::getFieldName,
                        Collectors.mapping(ValidationResult::getErrorMessage, Collectors.toList())
                ));
    }

    public LineResult withAdditionalValidation(ValidationResult result) {
        Builder builder = new Builder(this.lineNumber)
                .withParsedValues(this.parsedValues)
                .withValidationResults(this.fieldResults)
                .withValidationResult(result);

        return builder.build();
    }

    public <T> T accept(LineResultVisitor<T> visitor) {
        return visitor.visit(this);
    }

    public interface LineResultVisitor<T> {
        T visit(LineResult lineResult);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof LineResult)) return false;
        LineResult that = (LineResult) o;
        return lineNumber == that.lineNumber &&
                valid == that.valid &&
                parsedValues.equals(that.parsedValues) &&
                fieldResults.equals(that.fieldResults);
    }

    @Override
    public int hashCode() {
        return Objects.hash(lineNumber, parsedValues, fieldResults, valid);
    }

    @Override
    public String toString() {
        return String.format("LineResult[line=%d, valid=%b, fields=%d, errors=%d]",
                lineNumber, valid, parsedValues.size(), getErrorResults().size());
    }
}
