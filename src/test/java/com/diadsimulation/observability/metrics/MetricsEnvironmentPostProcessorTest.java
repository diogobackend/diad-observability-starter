package com.diadsimulation.observability.metrics;

import org.junit.jupiter.api.Test;
import org.springframework.boot.SpringApplication;
import org.springframework.core.Ordered;
import org.springframework.mock.env.MockEnvironment;

import static org.assertj.core.api.Assertions.assertThat;

class MetricsEnvironmentPostProcessorTest {

    private static final String OBSERVABILITY_ENABLED = "diad.observability.enabled";
    private static final String METRICS_ENABLED = "diad.observability.metrics.enabled";

    private static final String DEFAULT_EXPORT_ENABLED = "management.defaults.metrics.export.enabled";
    private static final String PROMETHEUS_ENABLED = "management.prometheus.metrics.export.enabled";
    private static final String APPLICATION_TAG = "management.metrics.tags.application";
    private static final String APPLICATION_NAME = "spring.application.name";

    private static final String HTTP_PERCENTILES_HISTOGRAM =
            "management.metrics.distribution.percentiles-histogram.http.server.requests";

    private static final String DEFAULT_APPLICATION = "diad-application";
    private static final String CUSTOM_APPLICATION = "diad-auth-service";
    private static final String CUSTOM_TAG = "custom-application";

    private final MockEnvironment environment = new MockEnvironment();

    private final SpringApplication application = new SpringApplication();

    private final MetricsEnvironmentPostProcessor processor =
            new MetricsEnvironmentPostProcessor();

    @Test
    void shouldEnablePrometheusByDefault() {
        processEnvironment();

        assertThat(environment.getProperty(PROMETHEUS_ENABLED, Boolean.class))
                .isTrue();
    }

    @Test
    void shouldConfigureDefaultApplicationTag() {
        processEnvironment();

        assertThat(environment.getProperty(APPLICATION_TAG))
                .isEqualTo(DEFAULT_APPLICATION);
    }

    @Test
    void shouldUseConfiguredApplicationName() {
        environment.setProperty(APPLICATION_NAME, CUSTOM_APPLICATION);

        processEnvironment();

        assertThat(environment.getProperty(APPLICATION_TAG))
                .isEqualTo(CUSTOM_APPLICATION);
    }

    @Test
    void shouldDisableMetricsExportWhenObservabilityIsDisabled() {
        environment.setProperty(OBSERVABILITY_ENABLED, "false");

        processEnvironment();

        assertMetricsExportDisabled();
    }

    @Test
    void shouldDisableMetricsExportWhenMetricsAreDisabled() {
        environment.setProperty(METRICS_ENABLED, "false");

        processEnvironment();

        assertMetricsExportDisabled();
    }

    @Test
    void shouldNotConfigureApplicationTagWhenMetricsAreDisabled() {
        environment.setProperty(METRICS_ENABLED, "false");

        processEnvironment();

        assertThat(environment.getProperty(APPLICATION_TAG))
                .isNull();
    }

    @Test
    void shouldPreserveExplicitPrometheusConfiguration() {
        environment.setProperty(PROMETHEUS_ENABLED, "false");

        processEnvironment();

        assertThat(environment.getProperty(PROMETHEUS_ENABLED, Boolean.class))
                .isFalse();
    }

    @Test
    void shouldPreserveCustomApplicationTag() {
        environment.setProperty(APPLICATION_TAG, CUSTOM_TAG);

        processEnvironment();

        assertThat(environment.getProperty(APPLICATION_TAG))
                .isEqualTo(CUSTOM_TAG);
    }

    @Test
    void shouldPreserveExplicitDefaultExportConfiguration() {
        environment.setProperty(METRICS_ENABLED, "false");
        environment.setProperty(DEFAULT_EXPORT_ENABLED, "true");

        processEnvironment();

        assertThat(environment.getProperty(DEFAULT_EXPORT_ENABLED, Boolean.class))
                .isTrue();
    }

    @Test
    void shouldNotOverrideDefaultExportWhenMetricsAreEnabled() {
        processEnvironment();

        assertThat(environment.getProperty(DEFAULT_EXPORT_ENABLED))
                .isNull();
    }

    @Test
    void shouldEnableHttpPercentilesHistogramByDefault() {
        processEnvironment();

        assertThat(environment.getProperty(HTTP_PERCENTILES_HISTOGRAM, Boolean.class))
                .isTrue();
    }

    @Test
    void shouldNotConfigureHttpHistogramWhenMetricsAreDisabled() {
        environment.setProperty(METRICS_ENABLED, "false");

        processEnvironment();

        assertThat(environment.getProperty(HTTP_PERCENTILES_HISTOGRAM))
                .isNull();
    }

    @Test
    void shouldNotConfigureHttpHistogramWhenObservabilityIsDisabled() {
        environment.setProperty(OBSERVABILITY_ENABLED, "false");

        processEnvironment();

        assertThat(environment.getProperty(HTTP_PERCENTILES_HISTOGRAM))
                .isNull();
    }

    @Test
    void shouldPreserveExplicitHttpHistogramConfiguration() {
        environment.setProperty(HTTP_PERCENTILES_HISTOGRAM, "false");

        processEnvironment();

        assertThat(environment.getProperty(HTTP_PERCENTILES_HISTOGRAM, Boolean.class))
                .isFalse();
    }

    @Test
    void shouldHaveLowestPrecedence() {
        assertThat(processor.getOrder())
                .isEqualTo(Ordered.LOWEST_PRECEDENCE);
    }

    private void assertMetricsExportDisabled() {
        assertThat(environment.getProperty(DEFAULT_EXPORT_ENABLED, Boolean.class))
                .isFalse();

        assertThat(environment.getProperty(PROMETHEUS_ENABLED, Boolean.class))
                .isFalse();
    }

    private void processEnvironment() {
        processor.postProcessEnvironment(environment, application);
    }
}
