package com.diadsimulation.observability.metrics;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import io.micrometer.prometheusmetrics.PrometheusMeterRegistry;
import org.junit.jupiter.api.Test;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;

class MetricsIntegrationTest {

    private static final String APPLICATION_NAME = "diad-test-service";
    private static final String APPLICATION_PROPERTY = "--spring.application.name=" + APPLICATION_NAME;

    private static final String COUNTER_NAME = "diad.test.operations";
    private static final String TIMER_NAME = "diad.test.duration";
    private static final String APPLICATION_TAG = "application";

    private static final String TRACING_DISABLED = "--management.tracing.export.enabled=false";
    private static final String OTLP_DISABLED = "--management.otlp.metrics.export.enabled=false";
    private static final String METRICS_DISABLED = "--diad.observability.metrics.enabled=false";

    private static final long DURATION_MS = 150L;

    @Test
    void shouldRegisterMeterRegistry() {
        try (var context = createApplication().run(APPLICATION_PROPERTY)) {
            assertThat(context.getBean(MeterRegistry.class))
                    .isNotNull();
        }
    }

    @Test
    void shouldRegisterPrometheusMeterRegistry() {
        try (var context = createApplication().run(APPLICATION_PROPERTY)) {
            assertThat(context.getBean(PrometheusMeterRegistry.class))
                    .isNotNull();
        }
    }

    @Test
    void shouldRegisterAndIncrementCounter() {
        try (var context = createApplication().run(APPLICATION_PROPERTY)) {
            var registry = context.getBean(PrometheusMeterRegistry.class);

            var counter = Counter.builder(COUNTER_NAME)
                    .register(registry);

            counter.increment();

            assertThat(counter.count()).isEqualTo(1.0);
        }
    }

    @Test
    void shouldRegisterAndRecordTimer() {
        try (var context = createApplication().run(APPLICATION_PROPERTY)) {
            var registry = context.getBean(PrometheusMeterRegistry.class);

            var timer = Timer.builder(TIMER_NAME)
                    .register(registry);

            timer.record(DURATION_MS, TimeUnit.MILLISECONDS);

            assertThat(timer.count()).isEqualTo(1L);

            assertThat(timer.totalTime(TimeUnit.MILLISECONDS))
                    .isEqualTo((double) DURATION_MS);
        }
    }

    @Test
    void shouldIncludeApplicationTag() {
        try (var context = createApplication().run(APPLICATION_PROPERTY)) {
            var registry = context.getBean(PrometheusMeterRegistry.class);

            var counter = registry.counter(COUNTER_NAME);

            assertThat(counter.getId().getTag(APPLICATION_TAG))
                    .isEqualTo(APPLICATION_NAME);
        }
    }

    @Test
    void shouldExposeMetricsInPrometheusFormat() {
        try (var context = createApplication().run(APPLICATION_PROPERTY)) {
            var registry = context.getBean(PrometheusMeterRegistry.class);

            registry.counter(COUNTER_NAME).increment();

            assertThat(registry.scrape())
                    .contains("diad_test_operations_total")
                    .contains("application=\"" + APPLICATION_NAME + "\"");
        }
    }

    @Test
    void shouldNotRegisterPrometheusWhenMetricsAreDisabled() {
        try (var context = createApplication()
                .run(APPLICATION_PROPERTY, METRICS_DISABLED)) {

            assertThat(context.getBeansOfType(PrometheusMeterRegistry.class))
                    .isEmpty();
        }
    }

    private SpringApplicationBuilder createApplication() {
        return new SpringApplicationBuilder(TestConfiguration.class)
                .web(WebApplicationType.NONE)
                .properties(
                        TRACING_DISABLED.substring(2),
                        OTLP_DISABLED.substring(2)
                );
    }

    @Configuration(proxyBeanMethods = false)
    @EnableAutoConfiguration
    static class TestConfiguration {
    }
}
