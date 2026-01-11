package io.github.coderyassin.csv.processing.core.parser;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Represents the complete contents of a CSV file parsed in an immutable and thread-safe manner.
 * The headers define the order and names of the columns.
 * Each row is represented by an immutable map associating column name → value.
 */
public record ParsedCsv(
        List<String> headers,
        List<Map<String, String>> rows,
        ParsingMetrics metrics
) {

    public ParsedCsv {
        headers = List.copyOf(headers);
        rows = List.copyOf(rows);
    }

    /**
     * @return An immutable view of the headers
     */
    public List<String> headers() {
        return Collections.unmodifiableList(headers);
    }

    /**
     * @return An immutable view of the lines
     */
    public List<Map<String, String>> rows() {
        return Collections.unmodifiableList(rows);
    }

    /**
     * @return The number of rows (excluding header)
     */
    public int rowCount() {
        return rows.size();
    }

    /**
     * @return The number of columns
     */
    public int columnCount() {
        return headers.size();
    }

    /**
     * @return True if the CSV is empty (no data rows)
     */
    public boolean isEmpty() {
        return rows.isEmpty();
    }
}
