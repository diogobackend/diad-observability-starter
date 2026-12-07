package com.diadsimulation.observability.tracing;

import com.diadsimulation.observability.logging.LoggingContext;
import io.micrometer.context.ContextRegistry;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.annotation.Configuration;
import reactor.core.publisher.Hooks;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;
import reactor.test.StepVerifier;

import static com.diadsimulation.observability.constants.LoggingConstants.CORRELATION_ID;
import static org.assertj.core.api.Assertions.assertThat;

class ReactiveContextPropagationIntegrationTest {

    private static final String CORRELATION_VALUE = "correlation-123";
    private static final String CONTEXT_PROPAGATION = "spring.reactor.context-propagation";
    private static final String AUTO_PROPAGATION = "auto";
    private static final String OTLP_DISABLED = "management.otlp.metrics.export.enabled=false";
    private static final String TRACING_DISABLED = "management.tracing.enabled=false";

    @AfterEach
    void tearDown() {
        Hooks.disableAutomaticContextPropagation();
        LoggingContext.clear();
    }

    @Test
    void shouldPropagateCorrelationIdAcrossThreads() {
        var originalThread = Thread.currentThread();

        try (var context = new SpringApplicationBuilder(TestConfiguration.class)
                .web(WebApplicationType.NONE)
                .properties(OTLP_DISABLED, TRACING_DISABLED)
                .run()) {

            assertThat(context.getEnvironment().getProperty(CONTEXT_PROPAGATION))
                    .isEqualTo(AUTO_PROPAGATION);

            assertThat(ContextRegistry.getInstance().getThreadLocalAccessors())
                    .anyMatch(accessor -> CORRELATION_ID.equals(accessor.key()));

            var result = Mono.fromCallable(() -> validateContext(originalThread))
                    .subscribeOn(Schedulers.boundedElastic())
                    .contextWrite(ctx -> ctx.put(CORRELATION_ID, CORRELATION_VALUE));

            StepVerifier.create(result)
                    .expectNext(CORRELATION_VALUE)
                    .verifyComplete();

            assertThat(LoggingContext.get(CORRELATION_ID)).isNull();
        }
    }

    private String validateContext(Thread originalThread) {
        assertThat(Thread.currentThread()).isNotSameAs(originalThread);

        var correlationId = LoggingContext.get(CORRELATION_ID);

        assertThat(correlationId).isEqualTo(CORRELATION_VALUE);

        return correlationId;
    }

    @Configuration(proxyBeanMethods = false)
    @EnableAutoConfiguration
    static class TestConfiguration {
    }
}
