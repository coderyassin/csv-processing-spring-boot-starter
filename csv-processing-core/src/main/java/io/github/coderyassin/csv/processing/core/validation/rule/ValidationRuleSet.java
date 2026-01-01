package io.github.coderyassin.csv.processing.core.validation.rule;

import io.github.coderyassin.csv.processing.core.model.FileType;

import java.util.ArrayList;
import java.util.List;

public class ValidationRuleSet {

    private final String fileType;
    private final List<FieldRule> fieldRules;
    private final List<LineRule> lineRules;

    private ValidationRuleSet(String fileType, List<FieldRule> fieldRules, List<LineRule> lineRules) {
        this.fileType = fileType;
        this.fieldRules = List.copyOf(fieldRules);
        this.lineRules = List.copyOf(lineRules);
    }

    private ValidationRuleSet(Builder builder) {
        this.fileType = builder.fileType;
        this.fieldRules = List.copyOf(builder.fieldRules);
        this.lineRules = List.copyOf(builder.lineRules);
    }

    public static Builder forCsv() {
        return new Builder(FileType.CSV.name())
                .withDefaultFieldRules()
                .withDefaultLineRules();
    }

    public static Builder forExcel() {
        return new Builder(FileType.EXCEL.name())
                .withDefaultFieldRules()
                .withDefaultLineRules();
    }

    public static Builder custom(String fileType) {
        return new Builder(fileType);
    }

    public static class Builder {
        private String fileType;
        private List<FieldRule> fieldRules = new ArrayList<>();
        private List<LineRule> lineRules = new ArrayList<>();

        private Builder(String fileType) {
            this.fileType = fileType;
        }

        public Builder withDefaultFieldRules() {
            this.fieldRules = defaultFieldRules();
            return this;
        }

        public Builder withDefaultLineRules() {
            this.lineRules = defaultLineRules();
            return this;
        }

        public Builder addFieldRule(FieldRule rule) {
            this.fieldRules.add(rule);
            return this;
        }

        public Builder fieldRules(List<FieldRule> rules) {
            this.fieldRules.addAll(rules);
            return this;
        }

        public Builder addLineRule(LineRule rule) {
            this.lineRules.add(rule);
            return this;
        }

        public Builder lineRules(List<LineRule> rules) {
            this.lineRules.addAll(rules);
            return this;
        }

        public ValidationRuleSet build() {
            return new ValidationRuleSet(fileType, fieldRules, lineRules);
        }

        private static List<FieldRule> defaultFieldRules() {
            return List.of();
        }

        private static List<LineRule> defaultLineRules() {
            return List.of();
        }
    }
}
