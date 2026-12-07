package com.diadsimulation.observability.tracing;

import org.junit.jupiter.api.Test;
import org.springframework.boot.SpringApplication;
import org.springframework.core.Ordered;
import org.springframework.mock.env.MockEnvironment;

import static org.assertj.core.api.Assertions.assertThat;

class TracingEnvironmentPostProcessorTest {

    private static final String OBSERVABILITY_ENABLED = "diad.observability.enabled";
    private static final String TRACING_ENABLED = "diad.observability.tracing.enabled";

    private static final String EXPORT_ENABLED = "management.tracing.export.enabled";
    private static final String SAMPLING_PROBABILITY = "management.tracing.sampling.probability";
    private static final String PROPAGATION_TYPE = "management.tracing.propagation.type";

    private static final String DEFAULT_SAMPLING = "0.1";
    private static final String CUSTOM_SAMPLING = "1.0";
    private static final String DEFAULT_PROPAGATION = "W3C";
    private static final String CUSTOM_PROPAGATION = "B3";

    private final MockEnvironment environment = new MockEnvironment();

    private final SpringApplication application = new SpringApplication();

    private final TracingEnvironmentPostProcessor processor =
            new TracingEnvironmentPostProcessor();

    @Test
    void shouldEnableTracingExportByDefault() {
        processEnvironment();

        assertThat(environment.getProperty(EXPORT_ENABLED, Boolean.class))
                .isTrue();
    }

    @Test
    void shouldConfigureDefaultSamplingProbability() {
        processEnvironment();

        assertThat(environment.getProperty(SAMPLING_PROBABILITY))
                .isEqualTo(DEFAULT_SAMPLING);
    }

    @Test
    void shouldConfigureDefaultPropagationType() {
        processEnvironment();

        assertThat(environment.getProperty(PROPAGATION_TYPE))
                .isEqualTo(DEFAULT_PROPAGATION);
    }

    @Test
    void shouldDisableTracingExportWhenObservabilityIsDisabled() {
        environment.setProperty(OBSERVABILITY_ENABLED, "false");

        processEnvironment();

        assertThat(environment.getProperty(EXPORT_ENABLED, Boolean.class))
                .isFalse();
    }

    @Test
    void shouldDisableTracingExportWhenTracingIsDisabled() {
        environment.setProperty(TRACING_ENABLED, "false");

        processEnvironment();

        assertThat(environment.getProperty(EXPORT_ENABLED, Boolean.class))
                .isFalse();
    }

    @Test
    void shouldNotConfigureSamplingWhenTracingIsDisabled() {
        environment.setProperty(TRACING_ENABLED, "false");

        processEnvironment();

        assertThat(environment.getProperty(SAMPLING_PROBABILITY))
                .isNull();
    }

    @Test
    void shouldNotConfigurePropagationWhenTracingIsDisabled() {
        environment.setProperty(TRACING_ENABLED, "false");

        processEnvironment();

        assertThat(environment.getProperty(PROPAGATION_TYPE))
                .isNull();
    }

    @Test
    void shouldPreserveCustomSamplingProbability() {
        environment.setProperty(SAMPLING_PROBABILITY, CUSTOM_SAMPLING);

        processEnvironment();

        assertThat(environment.getProperty(SAMPLING_PROBABILITY))
                .isEqualTo(CUSTOM_SAMPLING);
    }

    @Test
    void shouldPreserveCustomPropagationType() {
        environment.setProperty(PROPAGATION_TYPE, CUSTOM_PROPAGATION);

        processEnvironment();

        assertThat(environment.getProperty(PROPAGATION_TYPE))
                .isEqualTo(CUSTOM_PROPAGATION);
    }

    @Test
    void shouldPreserveExplicitExportConfiguration() {
        environment.setProperty(EXPORT_ENABLED, "false");

        processEnvironment();

        assertThat(environment.getProperty(EXPORT_ENABLED, Boolean.class))
                .isFalse();
    }

    @Test
    void shouldHaveLowestPrecedence() {
        assertThat(processor.getOrder())
                .isEqualTo(Ordered.LOWEST_PRECEDENCE);
    }

    private void processEnvironment() {
        processor.postProcessEnvironment(environment, application);
    }
}
