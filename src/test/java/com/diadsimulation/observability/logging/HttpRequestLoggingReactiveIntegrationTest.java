package com.diadsimulation.observability.logging;

import com.diadsimulation.observability.filter.CorrelationIdWebFilter;
import com.diadsimulation.observability.filter.HttpRequestLoggingWebFilter;
import com.diadsimulation.observability.tracing.CorrelationIdGenerator;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(OutputCaptureExtension.class)
class HttpRequestLoggingReactiveIntegrationTest {

    private static final String CORRELATION_HEADER = "X-Correlation-ID";
    private static final String CORRELATION_VALUE = "correlation-123";
    private static final String REQUEST_METHOD = "GET";
    private static final String REQUEST_PATH = "/api/candidates";
    private static final String REQUEST_COMPLETED = "HTTP request completed";
    private static final String REQUEST_FAILED = "HTTP request failed";
    private static final String ERROR_MESSAGE = "Request execution failed";

    private static final String STRUCTURED_ENABLED =
            "diad.observability.logging.structured=true";

    private final CorrelationIdWebFilter correlationFilter =
            new CorrelationIdWebFilter(new CorrelationIdGenerator(), CORRELATION_HEADER);

    private final HttpRequestLoggingWebFilter loggingFilter =
            new HttpRequestLoggingWebFilter();

    @AfterEach
    void tearDown() {
        LoggingContext.clear();
    }

    @Test
    void shouldGenerateStructuredHttpRequestLog(CapturedOutput output) {
        try (var context = new SpringApplicationBuilder(TestConfiguration.class)
                .web(WebApplicationType.NONE)
                .properties(STRUCTURED_ENABLED)
                .run()) {

            var exchange = createExchange();

            StepVerifier.create(correlationFilter.filter(exchange, this::executeLoggingFilter))
                    .verifyComplete();

            assertThat(output.getOut())
                    .contains(jsonField("message", REQUEST_COMPLETED))
                    .contains(jsonField("correlationId", CORRELATION_VALUE))
                    .contains(jsonField("httpMethod", REQUEST_METHOD))
                    .contains(jsonField("httpPath", REQUEST_PATH))
                    .contains(jsonField("httpStatus", "200"))
                    .containsPattern("\"durationMs\":\"\\d+\"");

            assertThat(exchange.getResponse().getHeaders().getFirst(CORRELATION_HEADER))
                    .isEqualTo(CORRELATION_VALUE);

            assertThat(LoggingContext.getContext()).isEmpty();
        }
    }

    @Test
    void shouldGenerateStructuredErrorLog(CapturedOutput output) {
        try (var context = new SpringApplicationBuilder(TestConfiguration.class)
                .web(WebApplicationType.NONE)
                .properties(STRUCTURED_ENABLED)
                .run()) {

            var exchange = createExchange();

            StepVerifier.create(correlationFilter.filter(exchange, this::executeFailingFilter))
                    .expectErrorMessage(ERROR_MESSAGE)
                    .verify();

            assertThat(output.getOut())
                    .contains(jsonField("message", REQUEST_FAILED))
                    .contains(jsonField("correlationId", CORRELATION_VALUE))
                    .contains(jsonField("httpMethod", REQUEST_METHOD))
                    .contains(jsonField("httpPath", REQUEST_PATH))
                    .contains(jsonField("httpStatus", "500"))
                    .containsPattern("\"durationMs\":\"\\d+\"");

            assertThat(LoggingContext.getContext()).isEmpty();
        }
    }

    private MockServerWebExchange createExchange() {
        return MockServerWebExchange.from(
                MockServerHttpRequest.get(REQUEST_PATH)
                        .header(CORRELATION_HEADER, CORRELATION_VALUE)
                        .build()
        );
    }

    private Mono<Void> executeLoggingFilter(ServerWebExchange exchange) {
        return loggingFilter.filter(exchange, this::completeRequest);
    }

    private Mono<Void> executeFailingFilter(ServerWebExchange exchange) {
        return loggingFilter.filter(exchange, this::failRequest);
    }

    private Mono<Void> completeRequest(ServerWebExchange exchange) {
        exchange.getResponse().setStatusCode(HttpStatus.OK);

        return exchange.getResponse().setComplete();
    }

    private Mono<Void> failRequest(ServerWebExchange exchange) {
        return Mono.error(new IllegalStateException(ERROR_MESSAGE));
    }

    private String jsonField(String field, String value) {
        return "\"" + field + "\":\"" + value + "\"";
    }

    @Configuration(proxyBeanMethods = false)
    static class TestConfiguration {
    }
}
