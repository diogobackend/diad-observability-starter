package com.diadsimulation.observability.logging;

import io.opentelemetry.api.OpenTelemetry;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;

@AutoConfiguration(afterName =
        "org.springframework.boot.opentelemetry.autoconfigure.OpenTelemetrySdkAutoConfiguration")
@ConditionalOnBean(OpenTelemetry.class)
@ConditionalOnProperty(
        prefix = "diad.observability",
        name = {"enabled", "logging.enabled"},
        havingValue = "true",
        matchIfMissing = true
)
public class OpenTelemetryLoggingAutoConfiguration {

    @Bean
    public OpenTelemetryLogAppenderInstaller openTelemetryLogAppenderInstaller(
            OpenTelemetry openTelemetry
    ) {
        return new OpenTelemetryLogAppenderInstaller(openTelemetry);
    }

    public static final class OpenTelemetryLogAppenderInstaller {

        public OpenTelemetryLogAppenderInstaller(OpenTelemetry openTelemetry) {
            OpenTelemetryLogAppender.install(openTelemetry);
        }
    }
}
