package com.diadsimulation.observability.logging;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.AppenderBase;
import com.diadsimulation.observability.masking.SensitiveMessageMasker;
import io.opentelemetry.api.OpenTelemetry;
import io.opentelemetry.api.logs.Severity;
import io.opentelemetry.context.Context;

import java.time.Instant;

public final class OpenTelemetryLogAppender extends AppenderBase<ILoggingEvent> {

    private static volatile OpenTelemetry openTelemetry;

    private final SensitiveMessageMasker masker =
            new SensitiveMessageMasker();

    public static void install(OpenTelemetry telemetry) {
        openTelemetry = telemetry;
    }

    @Override
    protected void append(ILoggingEvent event) {
        OpenTelemetry telemetry = openTelemetry;

        if (telemetry == null) {
            return;
        }

        telemetry.getLogsBridge()
                .get(event.getLoggerName())
                .logRecordBuilder()
                .setTimestamp(Instant.ofEpochMilli(event.getTimeStamp()))
                .setContext(Context.current())
                .setSeverity(resolveSeverity(event.getLevel()))
                .setSeverityText(event.getLevel().toString())
                .setBody(masker.mask(event.getFormattedMessage()))
                .emit();
    }

    private Severity resolveSeverity(Level level) {
        return switch (level.toInt()) {
            case Level.TRACE_INT -> Severity.TRACE;
            case Level.DEBUG_INT -> Severity.DEBUG;
            case Level.INFO_INT -> Severity.INFO;
            case Level.WARN_INT -> Severity.WARN;
            case Level.ERROR_INT -> Severity.ERROR;
            default -> Severity.UNDEFINED_SEVERITY_NUMBER;
        };
    }
}
