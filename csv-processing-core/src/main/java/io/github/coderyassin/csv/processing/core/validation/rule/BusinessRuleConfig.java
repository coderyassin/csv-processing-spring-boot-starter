package io.github.coderyassin.csv.processing.core.validation.rule;

import javax.print.attribute.standard.Severity;
import java.util.Map;
import java.util.function.Predicate;

/**
 * Configuration for a business rule.
 */
public final class BusinessRuleConfig {
    private final String name;
    private final String description;
    private final Predicate<Map<String, String>> condition;
    private final String errorCode;
    private final String errorMessage;
    private final Severity severity;

    private BusinessRuleConfig(Builder builder) {
        this.name = builder.name;
        this.description = builder.description;
        this.condition = builder.condition;
        this.errorCode = builder.errorCode;
        this.errorMessage = builder.errorMessage;
        this.severity = builder.severity;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public Predicate<Map<String, String>> getCondition() {
        return condition;
    }

    public String getErrorCode() {
        return errorCode;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public Severity getSeverity() {
        return severity;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private String name;
        private String description;
        private Predicate<Map<String, String>> condition;
        private String errorCode;
        private String errorMessage;
        private Severity severity;

        private Builder() {}

        public Builder name(String name) {
            this.name = name;
            return this;
        }

        public Builder description(String description) {
            this.description = description;
            return this;
        }

        public Builder condition(Predicate<Map<String, String>> condition) {
            this.condition = condition;
            return this;
        }

        public Builder errorCode(String errorCode) {
            this.errorCode = errorCode;
            return this;
        }

        public Builder errorMessage(String errorMessage) {
            this.errorMessage = errorMessage;
            return this;
        }

        public Builder severity(Severity severity) {
            this.severity = severity;
            return this;
        }

        public BusinessRuleConfig build() {
            return new BusinessRuleConfig(this);
        }
    }
}
