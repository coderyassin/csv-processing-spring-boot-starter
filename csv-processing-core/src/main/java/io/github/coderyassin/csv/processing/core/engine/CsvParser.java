package io.github.coderyassin.csv.processing.core.engine;

import io.github.coderyassin.csv.processing.core.model.CsvFormat;

import java.io.InputStream;

/**
 * Main interface for parsing CSV files.
 * Designed to be robust, expandable, and suitable for real-world situations.
 */
public interface CsvParser {
    ParsedCsv parse(InputStream inputStream, CsvFormat format);
}
