package io.github.coderyassin.csv.processing.core.context;

import io.github.coderyassin.csv.processing.core.validation.ValidationOptions;
import io.github.coderyassin.csv.processing.core.validation.rule.FieldRuleSet;
import io.github.coderyassin.csv.processing.core.validation.rule.LineRule;
import io.github.coderyassin.csv.processing.core.validation.scope.ValidationScope;

import java.util.List;
import java.util.Map;

public interface CsvProcessingContext {

    /**
     * ex : CUSTOMER, PAYMENT, INVOICE
     * Useful for: logs, auditing, conditional rules ...
     */
    String fileType();

    Map<String, FieldRuleSet> fieldRules();

    List<LineRule> lineRules();

    /**
     * Engine execution strategy
     */
    Map<ValidationScope, ValidationOptions> validationOptions();

    Map<String, Object> attributes();
}

