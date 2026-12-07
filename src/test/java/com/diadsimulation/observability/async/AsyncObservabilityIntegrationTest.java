package com.diadsimulation.observability.async;

import com.diadsimulation.observability.logging.LoggingContext;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.EnableAsync;

import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

import static com.diadsimulation.observability.constants.LoggingConstants.CORRELATION_ID;
import static com.diadsimulation.observability.constants.LoggingConstants.TRACE_ID;
import static org.assertj.core.api.Assertions.assertThat;

class AsyncObservabilityIntegrationTest {

    private static final String CORRELATION_VALUE = "correlation-123";
    private static final String TRACE_VALUE = "trace-123";
    private static final long TIMEOUT_SECONDS = 5L;

    @AfterEach
    void tearDown() {
        LoggingContext.clear();
    }

    @Test
    void shouldPropagateMdcContextThroughAsyncMethod() throws Exception {
        try (var context = new SpringApplicationBuilder(TestConfiguration.class)
                .web(WebApplicationType.NONE)
                .run()) {

            var service = context.getBean(AsyncTestService.class);
            var originalThread = Thread.currentThread();

            LoggingContext.put(CORRELATION_ID, CORRELATION_VALUE);
            LoggingContext.put(TRACE_ID, TRACE_VALUE);

            var result = service.captureContext()
                    .get(TIMEOUT_SECONDS, TimeUnit.SECONDS);

            assertThat(result.thread()).isNotSameAs(originalThread);

            assertThat(result.context())
                    .containsEntry(CORRELATION_ID, CORRELATION_VALUE)
                    .containsEntry(TRACE_ID, TRACE_VALUE);

            assertThat(LoggingContext.get(CORRELATION_ID))
                    .isEqualTo(CORRELATION_VALUE);
        }
    }

    @Test
    void shouldNotLeakContextBetweenAsyncExecutions() throws Exception {
        try (var context = new SpringApplicationBuilder(TestConfiguration.class)
                .web(WebApplicationType.NONE)
                .run()) {

            var service = context.getBean(AsyncTestService.class);

            LoggingContext.put(CORRELATION_ID, CORRELATION_VALUE);

            var firstResult = service.captureContext()
                    .get(TIMEOUT_SECONDS, TimeUnit.SECONDS);

            assertThat(firstResult.context())
                    .containsEntry(CORRELATION_ID, CORRELATION_VALUE);

            LoggingContext.clear();

            var secondResult = service.captureContext()
                    .get(TIMEOUT_SECONDS, TimeUnit.SECONDS);

            assertThat(secondResult.context()).isEmpty();
        }
    }

    @Configuration(proxyBeanMethods = false)
    @EnableAutoConfiguration
    @EnableAsync
    static class TestConfiguration {

        @Bean
        AsyncTestService asyncTestService() {
            return new AsyncTestService();
        }
    }

    static class AsyncTestService {

        @Async
        public CompletableFuture<AsyncResult> captureContext() {
            return CompletableFuture.completedFuture(
                    new AsyncResult(
                            Thread.currentThread(),
                            LoggingContext.getContext()
                    )
            );
        }
    }

    record AsyncResult(
            Thread thread,
            Map<String, String> context
    ) {
    }
}
