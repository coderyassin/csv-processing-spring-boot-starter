package io.github.coderyassin.csv.processing.core.validation;

public final class ValidationOptions {

    /* =========================
     * 1. FLOW / STRATEGY
     * ========================= */
    private final boolean failFast;
    private final boolean stopOnFirstLineError;

    /* =========================
     * 2. HEADER / STRUCTURE
     * ========================= */
    private final boolean strictHeaders;
    private final boolean caseSensitiveHeaders;
    private final boolean allowExtraColumns;
    private final boolean allowMissingColumns;

    /* =========================
     * 3. VALUE NORMALIZATION
     * ========================= */
    private final boolean trimValues;
    private final boolean normalizeEmptyToNull;
    private final boolean normalizeBlankToNull;

    /* =========================
     * 4. NULL / EMPTY HANDLING
     * ========================= */
    private final boolean allowNullValues;
    private final boolean allowEmptyValues;

    /* =========================
     * 5. TYPE & FORMAT
     * ========================= */
    private final boolean strictTypeValidation;
    private final boolean stopOnTypeError;

    /* =========================
     * 6. LINE HANDLING
     * ========================= */
    private final boolean skipEmptyLines;
    private final boolean skipInvalidLines;
    private final boolean allowPartialLineValidation;

    /* =========================
     * 7. ERROR HANDLING
     * ========================= */
    private final boolean collectAllErrors;
    private final boolean includeTechnicalErrors;

    /* =========================
     * 8. PERFORMANCE / LIMITS
     * ========================= */
    private final int maxErrorsPerLine;
    private final int maxErrorsPerFile;
    private final int maxLines;

    /* =========================
     * Constructor (private)
     * ========================= */
    private ValidationOptions(Builder builder) {
        this.failFast = builder.failFast;
        this.stopOnFirstLineError = builder.stopOnFirstLineError;

        this.strictHeaders = builder.strictHeaders;
        this.caseSensitiveHeaders = builder.caseSensitiveHeaders;
        this.allowExtraColumns = builder.allowExtraColumns;
        this.allowMissingColumns = builder.allowMissingColumns;

        this.trimValues = builder.trimValues;
        this.normalizeEmptyToNull = builder.normalizeEmptyToNull;
        this.normalizeBlankToNull = builder.normalizeBlankToNull;

        this.allowNullValues = builder.allowNullValues;
        this.allowEmptyValues = builder.allowEmptyValues;

        this.strictTypeValidation = builder.strictTypeValidation;
        this.stopOnTypeError = builder.stopOnTypeError;

        this.skipEmptyLines = builder.skipEmptyLines;
        this.skipInvalidLines = builder.skipInvalidLines;
        this.allowPartialLineValidation = builder.allowPartialLineValidation;

        this.collectAllErrors = builder.collectAllErrors;
        this.includeTechnicalErrors = builder.includeTechnicalErrors;

        this.maxErrorsPerLine = builder.maxErrorsPerLine;
        this.maxErrorsPerFile = builder.maxErrorsPerFile;
        this.maxLines = builder.maxLines;
    }

    public boolean isFailFast() {
        return failFast;
    }

    public boolean isStopOnFirstLineError() {
        return stopOnFirstLineError;
    }

    public boolean isStrictHeaders() {
        return strictHeaders;
    }

    public boolean isCaseSensitiveHeaders() {
        return caseSensitiveHeaders;
    }

    public boolean isAllowExtraColumns() {
        return allowExtraColumns;
    }

    public boolean isAllowMissingColumns() {
        return allowMissingColumns;
    }

    public boolean isTrimValues() {
        return trimValues;
    }

    public boolean isNormalizeEmptyToNull() {
        return normalizeEmptyToNull;
    }

    public boolean isNormalizeBlankToNull() {
        return normalizeBlankToNull;
    }

    public boolean isAllowNullValues() {
        return allowNullValues;
    }

    public boolean isAllowEmptyValues() {
        return allowEmptyValues;
    }

    public boolean isStrictTypeValidation() {
        return strictTypeValidation;
    }

    public boolean isStopOnTypeError() {
        return stopOnTypeError;
    }

    public boolean isSkipEmptyLines() {
        return skipEmptyLines;
    }

    public boolean isSkipInvalidLines() {
        return skipInvalidLines;
    }

    public boolean isAllowPartialLineValidation() {
        return allowPartialLineValidation;
    }

    public boolean isCollectAllErrors() {
        return collectAllErrors;
    }

    public boolean isIncludeTechnicalErrors() {
        return includeTechnicalErrors;
    }

    public int getMaxErrorsPerLine() {
        return maxErrorsPerLine;
    }

    public int getMaxErrorsPerFile() {
        return maxErrorsPerFile;
    }

    public int getMaxLines() {
        return maxLines;
    }

    public static class Builder {

        /* Flow */
        private boolean failFast = false;
        private boolean stopOnFirstLineError = false;

        /* Headers */
        private boolean strictHeaders = true;
        private boolean caseSensitiveHeaders = false;
        private boolean allowExtraColumns = false;
        private boolean allowMissingColumns = false;

        /* Normalization */
        private boolean trimValues = true;
        private boolean normalizeEmptyToNull = true;
        private boolean normalizeBlankToNull = true;

        /* Null / empty */
        private boolean allowNullValues = false;
        private boolean allowEmptyValues = false;

        /* Type */
        private boolean strictTypeValidation = true;
        private boolean stopOnTypeError = true;

        /* Lines */
        private boolean skipEmptyLines = true;
        private boolean skipInvalidLines = false;
        private boolean allowPartialLineValidation = false;

        /* Errors */
        private boolean collectAllErrors = true;
        private boolean includeTechnicalErrors = false;

        /* Limits */
        private int maxErrorsPerLine = 50;
        private int maxErrorsPerFile = 1_000;
        private int maxLines = Integer.MAX_VALUE;

        // setters fluents
        public Builder failFast(boolean v) { this.failFast = v; return this; }
        public Builder strictHeaders(boolean v) { this.strictHeaders = v; return this; }
        public Builder trimValues(boolean v) { this.trimValues = v; return this; }
        public Builder maxErrorsPerFile(int v) { this.maxErrorsPerFile = v; return this; }

        public ValidationOptions build() {
            return new ValidationOptions(this);
        }
    }

}
