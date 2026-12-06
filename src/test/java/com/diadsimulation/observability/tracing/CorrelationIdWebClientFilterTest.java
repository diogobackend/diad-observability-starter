package com.diadsimulation.observability.tracing;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.web.reactive.function.client.ClientRequest;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.ExchangeFunction;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.net.URI;

import static com.diadsimulation.observability.constants.LoggingConstants.CORRELATION_ID;
import static org.assertj.core.api.Assertions.assertThat;

class CorrelationIdWebClientFilterTest {

    private static final String HEADER_NAME = "X-Correlation-ID";
    private static final String CUSTOM_HEADER_NAME = "X-Request-ID";
    private static final String CORRELATION_VALUE = "correlation-123";
    private static final String PREVIOUS_HEADER_VALUE = "previous-456";
    private static final String BLANK_VALUE = " ";
    private static final String ERROR_MESSAGE = "HTTP communication failed";
    private static final String REQUEST_URL = "http://localhost/test";

    private final CorrelationIdWebClientFilter filter =
            new CorrelationIdWebClientFilter(HEADER_NAME);

    private final ClientRequest request = ClientRequest
            .create(HttpMethod.GET, URI.create(REQUEST_URL))
            .build();

    private final ClientResponse response = ClientResponse
            .create(HttpStatus.OK)
            .build();

    @Test
    void shouldPropagateCorrelationId() {
        ExchangeFunction exchange = updatedRequest -> {
            assertThat(updatedRequest.headers().getFirst(HEADER_NAME))
                    .isEqualTo(CORRELATION_VALUE);

            return Mono.just(response);
        };

        var result = filter.filter(request, exchange)
                .contextWrite(context -> context.put(CORRELATION_ID, CORRELATION_VALUE));

        StepVerifier.create(result)
                .expectNext(response)
                .verifyComplete();
    }

    @Test
    void shouldPreserveRequestWhenCorrelationIdIsMissing() {
        ExchangeFunction exchange = updatedRequest -> {
            assertThat(updatedRequest).isSameAs(request);
            assertThat(updatedRequest.headers().containsHeader(HEADER_NAME))
                    .isFalse();

            return Mono.just(response);
        };

        StepVerifier.create(filter.filter(request, exchange))
                .expectNext(response)
                .verifyComplete();
    }

    @Test
    void shouldNotPropagateBlankCorrelationId() {
        ExchangeFunction exchange = updatedRequest -> {
            assertThat(updatedRequest).isSameAs(request);

            return Mono.just(response);
        };

        var result = filter.filter(request, exchange)
                .contextWrite(context -> context.put(CORRELATION_ID, BLANK_VALUE));

        StepVerifier.create(result)
                .expectNext(response)
                .verifyComplete();
    }

    @Test
    void shouldReplaceExistingCorrelationHeader() {
        var originalRequest = ClientRequest.from(request)
                .header(HEADER_NAME, PREVIOUS_HEADER_VALUE)
                .build();

        ExchangeFunction exchange = updatedRequest -> {
            assertThat(updatedRequest.headers().get(HEADER_NAME))
                    .containsExactly(CORRELATION_VALUE);

            return Mono.just(response);
        };

        var result = filter.filter(originalRequest, exchange)
                .contextWrite(context -> context.put(CORRELATION_ID, CORRELATION_VALUE));

        StepVerifier.create(result)
                .expectNext(response)
                .verifyComplete();
    }

    @Test
    void shouldSupportCustomHeaderName() {
        var customFilter = new CorrelationIdWebClientFilter(CUSTOM_HEADER_NAME);

        ExchangeFunction exchange = updatedRequest -> {
            assertThat(updatedRequest.headers().getFirst(CUSTOM_HEADER_NAME))
                    .isEqualTo(CORRELATION_VALUE);

            assertThat(updatedRequest.headers().containsHeader(HEADER_NAME))
                    .isFalse();

            return Mono.just(response);
        };

        var result = customFilter.filter(request, exchange)
                .contextWrite(context -> context.put(CORRELATION_ID, CORRELATION_VALUE));

        StepVerifier.create(result)
                .expectNext(response)
                .verifyComplete();
    }

    @Test
    void shouldPreserveExistingHeaderWhenContextIsEmpty() {
        var originalRequest = ClientRequest.from(request)
                .header(HEADER_NAME, PREVIOUS_HEADER_VALUE)
                .build();

        ExchangeFunction exchange = updatedRequest -> {
            assertThat(updatedRequest.headers().getFirst(HEADER_NAME))
                    .isEqualTo(PREVIOUS_HEADER_VALUE);

            return Mono.just(response);
        };

        StepVerifier.create(filter.filter(originalRequest, exchange))
                .expectNext(response)
                .verifyComplete();
    }

    @Test
    void shouldPropagateExecutionError() {
        ExchangeFunction exchange = updatedRequest ->
                Mono.error(new IllegalStateException(ERROR_MESSAGE));

        StepVerifier.create(filter.filter(request, exchange))
                .expectErrorMessage(ERROR_MESSAGE)
                .verify();
    }
}
