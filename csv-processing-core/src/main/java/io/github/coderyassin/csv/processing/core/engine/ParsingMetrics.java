package io.github.coderyassin.csv.processing.core.engine;

import java.time.Duration;

public record ParsingMetrics(long totalLines, Duration duration) {}