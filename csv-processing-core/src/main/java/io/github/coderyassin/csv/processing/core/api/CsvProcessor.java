package io.github.coderyassin.csv.processing.core.api;

import io.github.coderyassin.csv.processing.core.model.CsvProcessingRequest;
import io.github.coderyassin.csv.processing.core.model.CsvProcessingResult;

public interface CsvProcessor {

    CsvProcessingResult process(CsvProcessingRequest request);
}
