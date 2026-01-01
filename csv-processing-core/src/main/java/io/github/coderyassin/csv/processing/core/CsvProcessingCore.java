package io.github.coderyassin.csv.processing.core;

import io.github.coderyassin.csv.processing.core.engine.ParsedCsv;
import io.github.coderyassin.csv.processing.core.engine.ParsingMetrics;
import io.github.coderyassin.csv.processing.core.validation.rule.ValidationRuleSet;

import java.time.Duration;
import java.util.List;

public class CsvProcessingCore {
    public static void main(String[] args) {
        ValidationRuleSet validationRuleSet = ValidationRuleSet.forCsv()
                .fieldRules(List.of())
                .lineRules(List.of())
                .build();

        ParsedCsv parsedCsv = new ParsedCsv(List.of(), List.of(), new ParsingMetrics(150, Duration.ofDays(1)));

        ParsingMetrics metrics = parsedCsv.metrics();
    }
}
