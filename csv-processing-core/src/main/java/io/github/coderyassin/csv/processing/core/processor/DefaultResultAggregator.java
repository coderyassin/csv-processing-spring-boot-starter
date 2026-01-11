package io.github.coderyassin.csv.processing.core.processor;

import io.github.coderyassin.csv.processing.core.model.FileMetadata;
import io.github.coderyassin.csv.processing.core.model.LineResult;

import java.util.ArrayList;
import java.util.List;

public class DefaultResultAggregator implements ResultAggregator {

    private FileMetadata metadata;
    private final List<LineResult> lineResults = new ArrayList<>();

    private Long totalLines;
    private Long validLines;
    private Long invalidLines;


    @Override
    public void start(FileMetadata metadata) {
        this.metadata = metadata;
    }

    @Override
    public void aggregate(LineResult lineResult) {
        lineResults.add(lineResult);
        totalLines++;

        if(lineResult.isValid()) {
            validLines++;
        } else {
            invalidLines++;
        }
    }

    @Override
    public void end() {
        // TODO: global calculations
    }

    @Override
    public CsvProcessingResult getResult() {
        return CsvProcessingResult.builder(metadata)
                .withLineResults(lineResults)
                .build();
    }
}
