package com.diadsimulation.observability.logging;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.spi.ILoggingEvent;
import io.opentelemetry.api.OpenTelemetry;
import io.opentelemetry.api.logs.Logger;
import io.opentelemetry.api.logs.LoggerProvider;
import io.opentelemetry.api.logs.LogRecordBuilder;
import io.opentelemetry.api.logs.Severity;
import io.opentelemetry.context.Context;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.time.Instant;
import java.util.stream.Stream;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.RETURNS_SELF;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class OpenTelemetryLogAppenderTest {

    private static final String LOGGER_NAME = "diad-test-logger";
    private static final String MESSAGE = "Operation completed";
    private static final long TIMESTAMP = 1700000000000L;

    private final OpenTelemetry openTelemetry = mock(OpenTelemetry.class);
    private final LoggerProvider loggerProvider = mock(LoggerProvider.class);
    private final Logger logger = mock(Logger.class);

    private final LogRecordBuilder builder =
            mock(LogRecordBuilder.class, RETURNS_SELF);

    private final ILoggingEvent event = mock(ILoggingEvent.class);

    private final OpenTelemetryLogAppender appender =
            new OpenTelemetryLogAppender();

    @BeforeEach
    void setUp() {
        OpenTelemetryLogAppender.install(openTelemetry);

        when(openTelemetry.getLogsBridge()).thenReturn(loggerProvider);
        when(loggerProvider.get(LOGGER_NAME)).thenReturn(logger);
        when(logger.logRecordBuilder()).thenReturn(builder);

        when(event.getLoggerName()).thenReturn(LOGGER_NAME);
        when(event.getFormattedMessage()).thenReturn(MESSAGE);
        when(event.getTimeStamp()).thenReturn(TIMESTAMP);
        when(event.getLevel()).thenReturn(Level.INFO);

        appender.start();
    }

    @AfterEach
    void tearDown() {
        appender.stop();
        OpenTelemetryLogAppender.install(null);
    }

    @Test
    void shouldExportLogRecord() {
        appender.doAppend(event);

        verify(loggerProvider).get(LOGGER_NAME);
        verify(builder).setTimestamp(Instant.ofEpochMilli(TIMESTAMP));
        verify(builder).setContext(any(Context.class));
        verify(builder).setSeverity(Severity.INFO);
        verify(builder).setSeverityText("INFO");
        verify(builder).setBody(MESSAGE);
        verify(builder).emit();
    }

    @Test
    void shouldMaskSensitiveMessageBeforeExporting() {
        when(event.getFormattedMessage())
                .thenReturn("password=secret123");

        appender.doAppend(event);

        verify(builder).setBody("password=[REDACTED]");
        verify(builder).emit();
    }

    @Test
    void shouldIgnoreLogsWhenOpenTelemetryIsNotInstalled() {
        OpenTelemetryLogAppender.install(null);

        appender.doAppend(event);

        verifyNoInteractions(openTelemetry, loggerProvider, logger, builder);
    }

    @ParameterizedTest
    @MethodSource("severityMappings")
    void shouldMapLogbackLevelToOpenTelemetrySeverity(
            Level level,
            Severity severity
    ) {
        when(event.getLevel()).thenReturn(level);

        appender.doAppend(event);

        verify(builder).setSeverity(severity);
        verify(builder).setSeverityText(level.toString());
        verify(builder).emit();
    }

    private static Stream<Arguments> severityMappings() {
        return Stream.of(
                Arguments.of(Level.TRACE, Severity.TRACE),
                Arguments.of(Level.DEBUG, Severity.DEBUG),
                Arguments.of(Level.INFO, Severity.INFO),
                Arguments.of(Level.WARN, Severity.WARN),
                Arguments.of(Level.ERROR, Severity.ERROR),
                Arguments.of(Level.OFF, Severity.UNDEFINED_SEVERITY_NUMBER),
                Arguments.of(Level.ALL, Severity.UNDEFINED_SEVERITY_NUMBER)
        );
    }
}
