package io.github.coderyassin.csv.processing.core.model;

public enum FileType {

    CSV("csv"),
    EXCEL("xlsx"),
    TSV("tsv"),
    JSON("json");

    private final String extension;

    FileType(String extension) {
        this.extension = extension;
    }

    public String getExtension() {
        return extension;
    }

    @Override
    public String toString() {
        return name();
    }
}
