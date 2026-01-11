package io.github.coderyassin.csv.processing.core.validation.rule;

import org.apache.commons.lang3.Validate;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class FieldRuleSet {

    private final String fieldName;
    private final List<FieldRule> rules;

    private FieldRuleSet(Builder builder) {
        this.fieldName = builder.fieldName;
        this.rules = builder.rules;
    }

    public static Builder builder() {
        return new Builder();
    }

    public String getFieldName() {
        return fieldName;
    }

    public List<FieldRule> getRules() {
        return rules;
    }

    public static class Builder {
        private String fieldName;
        private List<FieldRule> rules;

        public Builder fieldName(String fieldName) {

            Validate.isTrue(Objects.nonNull(fieldName) && !fieldName.isBlank(),
                    "Field name cannot be null or empty");

            this.fieldName = fieldName;
            return this;
        }

        public Builder addFieldRule(FieldRule fieldRule) {

            Objects.requireNonNullElseGet(rules, () -> new ArrayList<FieldRule>())
                    .add(Objects.requireNonNull(fieldRule, "Field rule cannot be null"));

            return this;
        }

        public Builder rules(List<FieldRule> rules) {
            this.rules = rules;
            return this;
        }

        public FieldRuleSet build() {
            return new FieldRuleSet(this);
        }
    }
}
