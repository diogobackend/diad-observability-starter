package com.diadsimulation.observability.logging;

import io.opentelemetry.api.OpenTelemetry;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

class OpenTelemetryLoggingAutoConfigurationTest {

    private final OpenTelemetry openTelemetry =
            mock(OpenTelemetry.class);

    private final ApplicationContextRunner contextRunner =
            new ApplicationContextRunner()
                    .withConfiguration(AutoConfigurations.of(
                            OpenTelemetryLoggingAutoConfiguration.class
                    ));

    @AfterEach
    void tearDown() {
        OpenTelemetryLogAppender.install(null);
    }

    @Test
    void shouldConfigureAppenderInstallerByDefault() {
        contextRunner
                .withBean(OpenTelemetry.class, () -> openTelemetry)
                .run(context -> assertThat(context)
                        .hasSingleBean(
                                OpenTelemetryLoggingAutoConfiguration
                                        .OpenTelemetryLogAppenderInstaller.class
                        ));
    }

    @Test
    void shouldNotConfigureInstallerWithoutOpenTelemetry() {
        contextRunner.run(context -> assertThat(context)
                .doesNotHaveBean(
                        OpenTelemetryLoggingAutoConfiguration
                                .OpenTelemetryLogAppenderInstaller.class
                ));
    }

    @Test
    void shouldNotConfigureInstallerWhenObservabilityIsDisabled() {
        contextRunner
                .withBean(OpenTelemetry.class, () -> openTelemetry)
                .withPropertyValues("diad.observability.enabled=false")
                .run(context -> assertThat(context)
                        .doesNotHaveBean(
                                OpenTelemetryLoggingAutoConfiguration
                                        .OpenTelemetryLogAppenderInstaller.class
                        ));
    }

    @Test
    void shouldNotConfigureInstallerWhenLoggingIsDisabled() {
        contextRunner
                .withBean(OpenTelemetry.class, () -> openTelemetry)
                .withPropertyValues("diad.observability.logging.enabled=false")
                .run(context -> assertThat(context)
                        .doesNotHaveBean(
                                OpenTelemetryLoggingAutoConfiguration
                                        .OpenTelemetryLogAppenderInstaller.class
                        ));
    }

    @Test
    void shouldConfigureInstallerWhenExplicitlyEnabled() {
        contextRunner
                .withBean(OpenTelemetry.class, () -> openTelemetry)
                .withPropertyValues(
                        "diad.observability.enabled=true",
                        "diad.observability.logging.enabled=true"
                )
                .run(context -> assertThat(context)
                        .hasSingleBean(
                                OpenTelemetryLoggingAutoConfiguration
                                        .OpenTelemetryLogAppenderInstaller.class
                        ));
    }
}
