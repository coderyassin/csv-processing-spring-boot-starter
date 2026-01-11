package io.github.coderyassin.csv.processing.core.processor;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

public record CsvFormatSettings<T>(
        Class<T> model,
        char separator,
        char quoteCharacter,           // Character to surround text (e.g., ")
        char escapeCharacter,          // Escape character (e.g., \)
        boolean hasHeader,             // Indicates whether the first line is a header
        boolean ignoreLeadingWhiteSpace,
        boolean ignoreEmptyLine,
        int skipRows,                  // Number of lines to skip at the beginning
        Charset encoding // Encoding (e.g., UTF-8) to avoid reading errors
) {
    public CsvFormatSettings {
        Objects.requireNonNull(model, "Model class must not be null");
        if (encoding == null) encoding = StandardCharsets.UTF_8;
    }

    public static <T> CsvFormatSettingsBuilder<T> builder(Class<T> model) {
        return new CsvFormatSettingsBuilder<>(model);
    }

    public static class CsvFormatSettingsBuilder<T> {
        private final Class<T> model;
        private char separator = ',';
        private char quoteCharacter = '"';
        private char escapeCharacter = '\\';
        private boolean hasHeader = true;
        private boolean ignoreLeadingWhiteSpace = true;
        private boolean ignoreEmptyLine = true;
        private int skipRows = 0;
        private Charset encoding = StandardCharsets.UTF_8;

        private CsvFormatSettingsBuilder(Class<T> model) {
            this.model = model;
        }

        public CsvFormatSettingsBuilder<T> separator(char separator) { this.separator = separator; return this; }
        public CsvFormatSettingsBuilder<T> quoteCharacter(char quoteCharacter) { this.quoteCharacter = quoteCharacter; return this; }
        public CsvFormatSettingsBuilder<T> escapeCharacter(char escapeCharacter) { this.escapeCharacter = escapeCharacter; return this; }
        public CsvFormatSettingsBuilder<T> hasHeader(boolean hasHeader) { this.hasHeader = hasHeader; return this; }
        public CsvFormatSettingsBuilder<T> ignoreLeadingWhiteSpace(boolean ignore) { this.ignoreLeadingWhiteSpace = ignore; return this; }
        public CsvFormatSettingsBuilder<T> ignoreEmptyLine(boolean ignore) { this.ignoreEmptyLine = ignore; return this; }
        public CsvFormatSettingsBuilder<T> skipRows(int skipRows) { this.skipRows = skipRows; return this; }
        public CsvFormatSettingsBuilder<T> encoding(Charset encoding) { this.encoding = encoding; return this; }

        public CsvFormatSettings<T> build() {
            return new CsvFormatSettings<>(model, separator, quoteCharacter, escapeCharacter,
                    hasHeader, ignoreLeadingWhiteSpace, ignoreEmptyLine, skipRows, encoding);
        }
    }
}


