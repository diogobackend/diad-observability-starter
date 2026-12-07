package com.diadsimulation.observability.tracing;

import com.diadsimulation.observability.logging.LoggingContext;
import io.micrometer.tracing.Tracer;
import io.opentelemetry.api.OpenTelemetry;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.annotation.Configuration;

import static com.diadsimulation.observability.constants.LoggingConstants.SPAN_ID;
import static com.diadsimulation.observability.constants.LoggingConstants.TRACE_ID;
import static org.assertj.core.api.Assertions.assertThat;

class TracingIntegrationTest {

    private static final String EXPORT_DISABLED = "management.tracing.export.enabled=false";
    private static final String SAMPLING_ENABLED = "management.tracing.sampling.probability=1.0";
    private static final String OTLP_METRICS_DISABLED = "management.otlp.metrics.export.enabled=false";

    private static final String PARENT_SPAN_NAME = "parent-operation";
    private static final String CHILD_SPAN_NAME = "child-operation";

    @AfterEach
    void tearDown() {
        LoggingContext.clear();
    }

    @Test
    void shouldRegisterTracerAndOpenTelemetry() {
        try (var context = createApplication().run()) {
            assertThat(context.getBean(Tracer.class)).isNotNull();
            assertThat(context.getBean(OpenTelemetry.class)).isNotNull();
        }
    }

    @Test
    void shouldGenerateTraceAndSpanIdentifiers() {
        try (var context = createApplication().run()) {
            var tracer = context.getBean(Tracer.class);
            var span = tracer.nextSpan().name(PARENT_SPAN_NAME).start();

            try {
                assertThat(span.context().traceId())
                        .matches("[a-f0-9]{32}");

                assertThat(span.context().spanId())
                        .matches("[a-f0-9]{16}");
            } finally {
                span.end();
            }
        }
    }

    @Test
    void shouldPopulateMdcWithTracingIdentifiers() {
        try (var context = createApplication().run()) {
            var tracer = context.getBean(Tracer.class);
            var span = tracer.nextSpan().name(PARENT_SPAN_NAME).start();

            try (var scope = tracer.withSpan(span)) {
                assertThat(LoggingContext.get(TRACE_ID))
                        .isEqualTo(span.context().traceId());

                assertThat(LoggingContext.get(SPAN_ID))
                        .isEqualTo(span.context().spanId());
            } finally {
                span.end();
            }

            assertThat(LoggingContext.get(TRACE_ID)).isNull();
            assertThat(LoggingContext.get(SPAN_ID)).isNull();
        }
    }

    @Test
    void shouldPropagateTraceIdToChildSpan() {
        try (var context = createApplication().run()) {
            var tracer = context.getBean(Tracer.class);
            var parent = tracer.nextSpan().name(PARENT_SPAN_NAME).start();

            try (var scope = tracer.withSpan(parent)) {
                var child = tracer.nextSpan().name(CHILD_SPAN_NAME).start();

                try {
                    assertThat(child.context().traceId())
                            .isEqualTo(parent.context().traceId());

                    assertThat(child.context().spanId())
                            .isNotEqualTo(parent.context().spanId());
                } finally {
                    child.end();
                }
            } finally {
                parent.end();
            }
        }
    }

    private SpringApplicationBuilder createApplication() {
        return new SpringApplicationBuilder(TestConfiguration.class)
                .web(WebApplicationType.NONE)
                .properties(
                        EXPORT_DISABLED,
                        SAMPLING_ENABLED,
                        OTLP_METRICS_DISABLED
                );
    }

    @Configuration(proxyBeanMethods = false)
    @EnableAutoConfiguration
    static class TestConfiguration {
    }
}
