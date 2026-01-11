package io.github.coderyassin.csv.processing.core.context;

import io.github.coderyassin.csv.processing.core.validation.ValidationOptions;
import io.github.coderyassin.csv.processing.core.validation.rule.FieldRuleSet;
import io.github.coderyassin.csv.processing.core.validation.rule.LineRule;
import io.github.coderyassin.csv.processing.core.validation.scope.ValidationScope;

import java.util.List;
import java.util.Map;

public class DefaultCsvProcessingContext implements CsvProcessingContext {

    private final String fileType;
    private final Map<String, FieldRuleSet> fieldRules;
    private final List<LineRule> lineRules;
    private final Map<ValidationScope, ValidationOptions> validationOptions;
    private final Map<String, Object> attributes;

    private DefaultCsvProcessingContext(String fileType,
                                        Map<String, FieldRuleSet> fieldRules,
                                        List<LineRule> lineRules,
                                        Map<ValidationScope, ValidationOptions> validationOptions,
                                        Map<String, Object> attributes) {

        this.fileType = fileType;
        this.fieldRules = fieldRules;
        this.lineRules = lineRules;
        this.validationOptions = validationOptions;
        this.attributes = attributes;
    }

    public static CsvProcessingContext buildContext(String fileType,
                                                    Map<String, FieldRuleSet> fieldRules,
                                                    List<LineRule> lineRules,
                                                    Map<ValidationScope, ValidationOptions> validationOptions,
                                                    Map<String, Object> attributes) {

        CsvProcessingContext context = CsvProcessingContextBuilder.getInstance()
                .fileType(fileType)
                .addFieldsRules(fieldRules)
                .addLineRules(lineRules)
                .validationOptions(validationOptions)
                .attributes(attributes)
                .build();

        return new DefaultCsvProcessingContext(context.fileType(),
                context.fieldRules(),
                context.lineRules(),
                context.validationOptions(),
                context.attributes());
    }

    @Override
    public String fileType() {
        return this.fileType;
    }

    @Override
    public Map<String, FieldRuleSet> fieldRules() {
        return this.fieldRules;
    }

    @Override
    public List<LineRule> lineRules() {
        return this.lineRules;
    }

    @Override
    public Map<ValidationScope, ValidationOptions> validationOptions() {
        return this.validationOptions;
    }

    @Override
    public Map<String, Object> attributes() {
        return this.attributes;
    }
}
