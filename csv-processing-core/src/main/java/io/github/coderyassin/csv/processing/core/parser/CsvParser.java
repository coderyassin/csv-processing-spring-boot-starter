package io.github.coderyassin.csv.processing.core.parser;

import io.github.coderyassin.csv.processing.core.model.Model;
import io.github.coderyassin.csv.processing.core.processor.CsvFormatSettings;
import org.jspecify.annotations.NonNull;

import java.io.InputStream;

/**
 * Main interface for parsing CSV files.
 * Designed to be robust, expandable, and suitable for real-world situations.
 */
public interface CsvParser<T extends Model> {

    /**
     * @param inputStream the CSV stream (must not be null)
     * @param settings    (must not be null)
     * @return an instance of ParsedCsv containing a list of objects of type T
     * @throws NullPointerException si inputStream ou model est null.
     */
    ParsedCsv parse(@NonNull InputStream inputStream,  @NonNull CsvFormatSettings<T> settings);
}
