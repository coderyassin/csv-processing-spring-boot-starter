package io.github.coderyassin.csv.processing.core.processor;

import io.github.coderyassin.csv.processing.core.model.FileMetadata;
import io.github.coderyassin.csv.processing.core.model.LineResult;

public interface ResultAggregator {

    void start(FileMetadata metadata);

    void aggregate(LineResult lineResult);

    default void onError(Throwable ex) {}

    void end();

    CsvProcessingResult getResult();
}


