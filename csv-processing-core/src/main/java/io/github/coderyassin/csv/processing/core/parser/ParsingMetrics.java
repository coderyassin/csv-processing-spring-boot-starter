package io.github.coderyassin.csv.processing.core.parser;

import java.time.Duration;

public record ParsingMetrics(long totalLines, Duration duration) {}