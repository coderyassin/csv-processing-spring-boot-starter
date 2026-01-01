package io.github.coderyassin.csv.processing.core.validation.rule;

public class FieldRule {

    private String fieldName;   // CSV header name

    private String operator;  // EQUALS, NOT_NULL, REGEX, MAX_LENGTH...

    private Object expectedValue;

    private String errorCode;

    private String errorMessage;
}
