package io.github.coderyassin.csv.processing.core.parser;

import io.github.coderyassin.csv.processing.core.model.Model;
import io.github.coderyassin.csv.processing.core.processor.CsvFormatSettings;
import org.apache.commons.beanutils.BeanUtils;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.jspecify.annotations.NonNull;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

public class StandardCsvParser <T extends Model> implements CsvParser<T> {

    @Override
    public ParsedCsv parse(@NonNull InputStream inputStream, @NonNull CsvFormatSettings<T> settings) {

        CSVFormat csvFormat = CSVFormat.Builder.create()
                .setDelimiter(settings.separator())
                .setQuote(settings.quoteCharacter())
                .setEscape(settings.escapeCharacter())
                .setIgnoreHeaderCase(true)
                .setTrim(settings.ignoreLeadingWhiteSpace())
                .setIgnoreEmptyLines(settings.ignoreEmptyLine())
                .setSkipHeaderRecord(settings.hasHeader())
                .setHeader(settings.hasHeader() ? (String[]) null : null)
                .build();

        List<T> results = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, settings.encoding()))) {

            for (int i = 0; i < settings.skipRows(); i++) {
                reader.readLine();
            }

            try (CSVParser apacheParser = new CSVParser(reader, csvFormat)) {

                for (CSVRecord record : apacheParser) {

                    T entity = mapToModel(record, settings.model());

                    results.add(entity);
                }
            }

            return new ParsedCsv(null, null, null);

        } catch (Exception e) {
            throw new RuntimeException("Error processing CSV stream:" + e.getMessage(), e);
        }
    }

    private T mapToModel(CSVRecord record, Class<T> modelClass) throws Exception {

        T instance = modelClass.getDeclaredConstructor().newInstance();

        BeanUtils.populate(instance, record.toMap());

        return instance;
    }

}