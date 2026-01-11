package io.github.coderyassin.csv.processing.core.processor.impl;

import io.github.coderyassin.csv.processing.core.engine.RuleEngine;
import io.github.coderyassin.csv.processing.core.model.LineResult;
import io.github.coderyassin.csv.processing.core.parser.CsvParser;
import io.github.coderyassin.csv.processing.core.parser.ParsedCsv;
import io.github.coderyassin.csv.processing.core.processor.*;
import io.github.coderyassin.csv.processing.core.validation.CsvValidator;
import org.jspecify.annotations.NonNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class DefaultCsvProcessor implements CsvProcessor {

    private final CsvParser csvParser;
    private final RuleEngine ruleEngine;
    private final List<CsvValidator> validators;

    public DefaultCsvProcessor(CsvParser csvParser,
                               RuleEngine ruleEngine,
                               List<CsvValidator> validators) {
        this.csvParser = csvParser;
        this.ruleEngine = ruleEngine;
        this.validators = validators;
    }

    @Override
    public CsvProcessingResult process(@NonNull CsvProcessingRequest request) {

        ParsedCsv parsedCsv = csvParser.parse(request.getCsvInputStream(), request.getFormatSettings());

        List<LineResult> lineResults = new ArrayList<>();

        ResultAggregator resultAggregator = new DefaultResultAggregator();

        int lineNumber = 1;
        for (Map<String, String> row : parsedCsv.rows()) {

            LineResult lineResult =
                    ruleEngine.validate(lineNumber, row, request.getValidationRuleSet());

            resultAggregator.aggregate(lineResult);

            lineResults.add(lineResult);
            lineNumber++;
        }

        return null;
    }
}
