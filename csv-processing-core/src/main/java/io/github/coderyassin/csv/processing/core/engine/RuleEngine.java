package io.github.coderyassin.csv.processing.core.engine;

import io.github.coderyassin.csv.processing.core.model.LineResult;
import io.github.coderyassin.csv.processing.core.context.CsvValidationContext;
import io.github.coderyassin.csv.processing.core.validation.rule.ValidationRuleSet;

import java.util.List;
import java.util.Map;

public interface RuleEngine {

    LineResult validate(int lineNumber, Map<String, String> lineValues, ValidationRuleSet ruleSet);

    List<LineResult> validate(CsvValidationContext context);
}
