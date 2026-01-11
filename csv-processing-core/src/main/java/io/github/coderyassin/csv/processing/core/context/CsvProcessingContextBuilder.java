package io.github.coderyassin.csv.processing.core.context;

import io.github.coderyassin.csv.processing.core.validation.ValidationOptions;
import io.github.coderyassin.csv.processing.core.validation.rule.FieldRule;
import io.github.coderyassin.csv.processing.core.validation.rule.FieldRuleSet;
import io.github.coderyassin.csv.processing.core.validation.rule.LineRule;
import io.github.coderyassin.csv.processing.core.validation.scope.ValidationScope;

import java.util.*;

public class CsvProcessingContextBuilder {

    private String fileType;
    private Map<String, FieldRuleSet> fieldRules;
    private List<LineRule> lineRules;
    private Map<ValidationScope, ValidationOptions> validationOptions;
    private Map<String, Object> attributes;

    private CsvProcessingContextBuilder() {}

    public static CsvProcessingContextBuilder getInstance() {
        return new CsvProcessingContextBuilder();
    }

    public CsvProcessingContextBuilder fileType(String fileType) {
        this.fileType = fileType;
        return this;
    }

    public CsvProcessingContextBuilder addFieldRule(String field, FieldRule fieldRule) {

        Objects.requireNonNull(fieldRule, "fieldRule cannot be null");
        if (field == null || field.isBlank()) {
            throw new IllegalArgumentException("field cannot be null or blank");
        }

        if (Objects.isNull(this.fieldRules)) {
            this.fieldRules = new HashMap<>();
        }

        this.fieldRules.computeIfAbsent(field, k -> FieldRuleSet.builder()
                        .fieldName(k)
                        .rules(new ArrayList<>())
                        .build())
                .getRules()
                .add(fieldRule);

        return this;
    }

    public CsvProcessingContextBuilder addFieldRules(FieldRuleSet fieldRules) {

        Objects.requireNonNull(fieldRules, "fieldRules cannot be null");

        if(fieldRules.getRules() == null || fieldRules.getRules().isEmpty()) {
            throw new IllegalArgumentException("field rules cannot be null or empty");
        }

        if (fieldRules.getFieldName() == null || fieldRules.getFieldName().isBlank()) {
            throw new IllegalArgumentException("field cannot be null or blank");
        }

        if (Objects.isNull(this.fieldRules)) {
            this.fieldRules = new HashMap<>();
        }

        this.fieldRules.computeIfAbsent(fieldRules.getFieldName(), k -> FieldRuleSet.builder()
                        .fieldName(k)
                        .rules(new ArrayList<>())
                        .build())
                .getRules()
                .addAll(fieldRules.getRules());

        return this;
    }

    public CsvProcessingContextBuilder addFieldsRules(Map<String, FieldRuleSet> fieldRules) {

        if(fieldRules == null || fieldRules.isEmpty()) {
            throw new IllegalArgumentException("fieldRules cannot be null or empty");
        }

        fieldRules.forEach((k, v) -> addFieldRules(v));

        return this;
    }

    public CsvProcessingContextBuilder addLineRule(LineRule lineRule) {

        Objects.requireNonNull(lineRule, "lineRule cannot be null");

        this.lineRules = Optional.ofNullable(this.lineRules).orElseGet(ArrayList::new);

        this.lineRules.add(lineRule);

        return this;
    }

    public CsvProcessingContextBuilder addLineRules(List<LineRule> lineRules) {

        if(lineRules == null || lineRules.isEmpty()) {
            throw new IllegalArgumentException("lineRules cannot null or empty");
        }

        lineRules.forEach(this::addLineRule);

        return this;
    }

    public CsvProcessingContextBuilder validationOptions(Map<ValidationScope, ValidationOptions> validationOptions) {

        if(validationOptions == null || validationOptions.isEmpty()) {
            throw new IllegalArgumentException("fieldRules cannot be null or empty");
        }

        this.validationOptions = Optional.ofNullable(this.validationOptions).orElseGet(HashMap::new);

        validationOptions.putAll(validationOptions);

        return this;
    }

    public CsvProcessingContextBuilder attributes(Map<String, Object> attributes) {

        if(attributes == null || attributes.isEmpty()) {
            throw new IllegalArgumentException("attributes cannot be null or empty");
        }

        this.attributes = Optional.ofNullable(this.attributes).orElseGet(HashMap::new);

        this.attributes.putAll(attributes);

        return this;
    }

    public CsvProcessingContext build() {

        return new CsvProcessingContext(){

            @Override
            public String fileType() {
                return this.fileType();
            }

            @Override
            public Map<String, FieldRuleSet> fieldRules() {
                return this.fieldRules();
            }

            @Override
            public List<LineRule> lineRules() {
                return this.lineRules();
            }

            @Override
            public Map<ValidationScope, ValidationOptions> validationOptions() {
                return this.validationOptions();
            }

            @Override
            public Map<String, Object> attributes() {
                return this.attributes();
            }
        };
    }
}
