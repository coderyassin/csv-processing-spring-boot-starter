package io.github.coderyassin.csv.processing.core.processor.impl;

import io.github.coderyassin.csv.processing.core.processor.CsvProcessingRequest;
import io.github.coderyassin.csv.processing.core.processor.CsvProcessingResult;
import io.github.coderyassin.csv.processing.core.processor.CsvProcessor;
import io.github.coderyassin.csv.processing.core.validation.CsvValidator;

import java.util.List;

public class DefaultCsvProcessor implements CsvProcessor {

    private final List<CsvValidator> validators;

    public DefaultCsvProcessor(List<CsvValidator> validators) {
        this.validators = validators;
    }

    @Override
    public CsvProcessingResult process(CsvProcessingRequest request) {
        return null;
    }
}
