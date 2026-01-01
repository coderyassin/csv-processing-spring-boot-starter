package io.github.coderyassin.csv.processing.core.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Represents the immutable metadata of a CSV file after processing.
 * This class encapsulates all the statistical and descriptive information of the file.
 *
 * @author Yassin
 * @version 1.0
 */
public final class FileMetadata {

    private final String fileName;
    private final long fileSize;
    private final String fileType;
    private final long totalLines;
    private final long validLines;
    private final long invalidLines;
    private final List<String> headers;

    private FileMetadata(Builder builder) {
        this.fileName = Objects.requireNonNull(builder.fileName, "fileName cannot be null");
        this.fileSize = validatePositiveOrZero(builder.fileSize, "fileSize");
        this.fileType = Objects.requireNonNull(builder.fileType, "fileType cannot be null");
        this.totalLines = validatePositiveOrZero(builder.totalLines, "totalLines");
        this.validLines = validatePositiveOrZero(builder.validLines, "validLines");
        this.invalidLines = validatePositiveOrZero(builder.invalidLines, "invalidLines");
        this.headers = builder.headers != null
                ? Collections.unmodifiableList(new ArrayList<>(builder.headers))
                : Collections.emptyList();

        validateLinesCohesion();
    }

    private long validatePositiveOrZero(long value, String fieldName) {
        if (value < 0) {
            throw new IllegalArgumentException(fieldName + " cannot be negative: " + value);
        }
        return value;
    }

    private void validateLinesCohesion() {
        if (validLines + invalidLines != totalLines) {
            throw new IllegalArgumentException(
                    String.format("Inconsistency detected: validLines (%d) + invalidLines (%d) != totalLines (%d)",
                            validLines, invalidLines, totalLines)
            );
        }
    }

    public String getFileName() {
        return fileName;
    }

    public long getFileSize() {
        return fileSize;
    }

    public String getFileType() {
        return fileType;
    }

    public long getTotalLines() {
        return totalLines;
    }

    public long getValidLines() {
        return validLines;
    }

    public long getInvalidLines() {
        return invalidLines;
    }

    public List<String> getHeaders() {
        return headers;
    }

    /**
     * Calculate the validity rate of the lines as a percentage.
     *
     * @return the percentage of valid lines (0-100), or 0 if totalLines == 0
     */
    public double getValidityRate() {
        return totalLines == 0 ? 0.0 : (validLines * 100.0) / totalLines;
    }

    /**
     * Check if the file contains any errors.
     *
     * @return true if at least one line is invalid
     */
    public boolean hasErrors() {
        return invalidLines > 0;
    }

    /**
     * Returns the file size in a readable format.
     *
     * @return the formatted size (e.g., "1.5 MB", "500 KB")
     */
    public String getFormattedFileSize() {
        if (fileSize < 1024) return fileSize + " B";
        if (fileSize < 1024 * 1024) return String.format("%.2f KB", fileSize / 1024.0);
        if (fileSize < 1024 * 1024 * 1024) return String.format("%.2f MB", fileSize / (1024.0 * 1024));
        return String.format("%.2f GB", fileSize / (1024.0 * 1024 * 1024));
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        FileMetadata that = (FileMetadata) o;
        return fileSize == that.fileSize &&
                totalLines == that.totalLines &&
                validLines == that.validLines &&
                invalidLines == that.invalidLines &&
                Objects.equals(fileName, that.fileName) &&
                Objects.equals(fileType, that.fileType) &&
                Objects.equals(headers, that.headers);
    }

    @Override
    public int hashCode() {
        return Objects.hash(fileName, fileSize, fileType, totalLines, validLines, invalidLines, headers);
    }

    @Override
    public String toString() {
        return "FileMetadata{" +
                "fileName='" + fileName + '\'' +
                ", fileSize=" + getFormattedFileSize() +
                ", fileType='" + fileType + '\'' +
                ", totalLines=" + totalLines +
                ", validLines=" + validLines +
                ", invalidLines=" + invalidLines +
                ", validityRate=" + String.format("%.2f%%", getValidityRate()) +
                ", headersCount=" + headers.size() +
                '}';
    }

    /**
     * Creates a builder to construct an instance of FileMetadata.
     *
     * @return a new builder
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Creates a builder initialized with the values of an existing instance.
     * Useful for creating modified copies.
     *
     * @param metadata the source instance
     * @return an initialized builder
     */
    public static Builder builder(FileMetadata metadata) {
        return new Builder()
                .fileName(metadata.fileName)
                .fileSize(metadata.fileSize)
                .fileType(metadata.fileType)
                .totalLines(metadata.totalLines)
                .validLines(metadata.validLines)
                .invalidLines(metadata.invalidLines)
                .headers(new ArrayList<>(metadata.headers));
    }

    /**
     * Builder pour FileMetadata suivant le pattern Builder.
     */
    public static final class Builder {
        private String fileName;
        private long fileSize;
        private String fileType;
        private long totalLines;
        private long validLines;
        private long invalidLines;
        private List<String> headers;

        private Builder() {}

        /**
         * Sets the file name.
         *
         * @param fileName the file name (required)
         * @return this builder for chaining
         */
        public Builder fileName(String fileName) {
            this.fileName = fileName;
            return this;
        }

        /**
         * Defines the file size in bytes.
         *
         * @param fileSize the size in bytes
         * @return this builder for chaining
         */
        public Builder fileSize(long fileSize) {
            this.fileSize = fileSize;
            return this;
        }

        /**
         * Defines the file type.
         *
         * @param fileType the MIME type or extension (required)
         * @return this builder for chaining
         */
        public Builder fileType(String fileType) {
            this.fileType = fileType;
            return this;
        }

        /**
         * Defines the total number of rows.
         *
         * @param totalLines the total number of lines
         * @return this builder for chaining
         */
        public Builder totalLines(long totalLines) {
            this.totalLines = totalLines;
            return this;
        }

        /**
         * Defines the number of valid lines.
         *
         * @param validLines the number of valid lines
         * @return this builder for chaining
         */
        public Builder validLines(long validLines) {
            this.validLines = validLines;
            return this;
        }

        /**
         * Defines the number of invalid lines.
         *
         * @param invalidLines the number of invalid lines
         * @return this builder for chaining
         */
        public Builder invalidLines(long invalidLines) {
            this.invalidLines = invalidLines;
            return this;
        }

        /**
         * Defines the list of headers.
         *
         * @param headers the list of headers (maybe null)
         * @return this builder for chaining
         */
        public Builder headers(List<String> headers) {
            this.headers = headers;
            return this;
        }

        /**
         * Adds a header to the list.
         *
         * @param header the header to add
         * @return this builder for chaining
         */
        public Builder addHeader(String header) {
            if (this.headers == null) {
                this.headers = new ArrayList<>();
            }
            this.headers.add(header);
            return this;
        }

        /**
         * Builds the FileMetadata instance.
         *
         * @return a new immutable instance
         * @throws NullPointerException if fileName or fileType are null
         * @throws IllegalArgumentException if the numerical values are invalid or inconsistent
         */
        public FileMetadata build() {
            return new FileMetadata(this);
        }
    }
}
