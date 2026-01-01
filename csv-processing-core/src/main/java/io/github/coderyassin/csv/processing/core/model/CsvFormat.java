package io.github.coderyassin.csv.processing.core.model;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

public final class  CsvFormat {

    private final char delimiter;
    private final boolean hasHeader;
    private final Charset charset;

    private CsvFormat(char delimiter, boolean hasHeader, Charset charset) {
        this.delimiter = delimiter;
        this.hasHeader = hasHeader;
        this.charset = charset;
    }

    public char getDelimiter() {
        return delimiter;
    }

    public boolean isHasHeader() {
        return hasHeader;
    }

    public Charset getCharset() {
        return charset;
    }

    public static CsvFormat defaultFormat() {
        return new CsvFormat(';', true, StandardCharsets.UTF_8);
    }

    public static CsvFormat of(char delimiter, boolean hasHeader, Charset charset) {
        return new CsvFormat(delimiter, hasHeader, charset);
    }
}
