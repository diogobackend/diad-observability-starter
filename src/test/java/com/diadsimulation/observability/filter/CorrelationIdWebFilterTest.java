package com.diadsimulation.observability.filter;

import com.diadsimulation.observability.tracing.CorrelationIdGenerator;
import org.junit.jupiter.api.Test;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static com.diadsimulation.observability.constants.LoggingConstants.CORRELATION_ID;
import static org.assertj.core.api.Assertions.assertThat;

class CorrelationIdWebFilterTest {

    private static final String HEADER_NAME = "X-Correlation-ID";
    private static final String CUSTOM_HEADER_NAME = "X-Request-ID";
    private static final String VALID_CORRELATION_ID = "correlation-123";
    private static final String INVALID_CORRELATION_ID = "invalid@id";
    private static final String REQUEST_PATH = "/test";
    private static final String ERROR_MESSAGE = "Unexpected error";

    private final CorrelationIdGenerator generator = new CorrelationIdGenerator();

    private final CorrelationIdWebFilter filter =
            new CorrelationIdWebFilter(generator, HEADER_NAME);

    @Test
    void shouldPreserveReceivedCorrelationId() {
        var exchange = MockServerWebExchange.from(
                MockServerHttpRequest.get(REQUEST_PATH)
                        .header(HEADER_NAME, VALID_CORRELATION_ID)
        );

        var result = filter.filter(exchange, currentExchange ->
                Mono.deferContextual(context -> {
                    assertThat(context.getOrEmpty(CORRELATION_ID))
                            .contains(VALID_CORRELATION_ID);

                    return Mono.empty();
                })
        );

        StepVerifier.create(result).verifyComplete();

        assertThat(exchange.getResponse().getHeaders().getFirst(HEADER_NAME))
                .isEqualTo(VALID_CORRELATION_ID);
    }

    @Test
    void shouldGenerateCorrelationIdWhenHeaderIsMissing() {
        var exchange = MockServerWebExchange.from(
                MockServerHttpRequest.get(REQUEST_PATH)
        );

        var result = filter.filter(exchange, currentExchange ->
                Mono.deferContextual(context -> {
                    String correlationId = context.get(CORRELATION_ID);

                    assertThat(generator.isValid(correlationId)).isTrue();

                    assertThat(currentExchange.getResponse().getHeaders().getFirst(HEADER_NAME))
                            .isEqualTo(correlationId);

                    return Mono.empty();
                })
        );

        StepVerifier.create(result).verifyComplete();
    }

    @Test
    void shouldReplaceInvalidCorrelationId() {
        var exchange = MockServerWebExchange.from(
                MockServerHttpRequest.get(REQUEST_PATH)
                        .header(HEADER_NAME, INVALID_CORRELATION_ID)
        );

        var result = filter.filter(exchange, currentExchange ->
                Mono.deferContextual(context -> {
                    String correlationId = context.get(CORRELATION_ID);

                    assertThat(generator.isValid(correlationId)).isTrue();
                    assertThat(correlationId).isNotEqualTo(INVALID_CORRELATION_ID);

                    assertThat(currentExchange.getResponse().getHeaders().getFirst(HEADER_NAME))
                            .isEqualTo(correlationId);

                    return Mono.empty();
                })
        );

        StepVerifier.create(result).verifyComplete();
    }

    @Test
    void shouldSupportCustomHeaderName() {
        var customFilter = new CorrelationIdWebFilter(
                generator,
                CUSTOM_HEADER_NAME
        );

        var exchange = MockServerWebExchange.from(
                MockServerHttpRequest.get(REQUEST_PATH)
                        .header(CUSTOM_HEADER_NAME, VALID_CORRELATION_ID)
        );

        var result = customFilter.filter(exchange, currentExchange ->
                Mono.deferContextual(context -> {
                    assertThat(context.getOrEmpty(CORRELATION_ID))
                            .contains(VALID_CORRELATION_ID);

                    return Mono.empty();
                })
        );

        StepVerifier.create(result).verifyComplete();

        assertThat(exchange.getResponse().getHeaders().getFirst(CUSTOM_HEADER_NAME))
                .isEqualTo(VALID_CORRELATION_ID);

        assertThat(exchange.getResponse().getHeaders().getFirst(HEADER_NAME))
                .isNull();
    }

    @Test
    void shouldPropagateExecutionError() {
        var exchange = MockServerWebExchange.from(
                MockServerHttpRequest.get(REQUEST_PATH)
        );

        var result = filter.filter(exchange, currentExchange ->
                Mono.error(new IllegalStateException(ERROR_MESSAGE))
        );

        StepVerifier.create(result)
                .expectErrorMessage(ERROR_MESSAGE)
                .verify();
    }

    @Test
    void shouldNotLeakCorrelationIdOutsideReactiveContext() {
        var exchange = MockServerWebExchange.from(
                MockServerHttpRequest.get(REQUEST_PATH)
        );

        var result = filter.filter(exchange, currentExchange -> Mono.empty())
                .then(Mono.deferContextual(context ->
                        Mono.just(context.hasKey(CORRELATION_ID))
                ));

        StepVerifier.create(result)
                .expectNext(false)
                .verifyComplete();
    }
}
