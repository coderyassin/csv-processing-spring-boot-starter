package io.github.coderyassin.csv.processing.core;

import io.github.coderyassin.csv.processing.core.rule.ValidationRuleSet;

import java.util.List;

public class CsvProcessingCore {
    public static void main(String[] args) {
        ValidationRuleSet validationRuleSet = ValidationRuleSet.forCsv()
                .fieldRules(List.of())
                .lineRules(List.of())
                .build();


    }
}
