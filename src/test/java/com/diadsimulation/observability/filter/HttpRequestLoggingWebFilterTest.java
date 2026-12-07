package com.diadsimulation.observability.filter;

import com.diadsimulation.observability.logging.LoggingContext;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static com.diadsimulation.observability.constants.LoggingConstants.CORRELATION_ID;
import static com.diadsimulation.observability.constants.LoggingConstants.DURATION_MS;
import static com.diadsimulation.observability.constants.LoggingConstants.HTTP_METHOD;
import static com.diadsimulation.observability.constants.LoggingConstants.HTTP_PATH;
import static com.diadsimulation.observability.constants.LoggingConstants.HTTP_STATUS;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class HttpRequestLoggingWebFilterTest {

    private static final String REQUEST_PATH = "/api/candidates";
    private static final String CORRELATION_VALUE = "correlation-123";
    private static final String ERROR_MESSAGE = "Request execution failed";

    private final HttpRequestLoggingWebFilter filter =
            new HttpRequestLoggingWebFilter();

    private final MockServerWebExchange exchange =
            MockServerWebExchange.from(
                    MockServerHttpRequest.get(REQUEST_PATH).build()
            );

    private final WebFilterChain chain = mock(WebFilterChain.class);

    @AfterEach
    void tearDown() {
        LoggingContext.clear();
    }

    @Test
    void shouldExecuteFilterChain() {
        when(chain.filter(exchange)).thenReturn(Mono.empty());

        StepVerifier.create(filter.filter(exchange, chain))
                .verifyComplete();

        verify(chain).filter(exchange);
    }

    @Test
    void shouldCompleteWithoutExplicitResponseStatus() {
        when(chain.filter(exchange)).thenReturn(Mono.empty());

        StepVerifier.create(filter.filter(exchange, chain))
                .verifyComplete();
    }

    @Test
    void shouldPreserveExplicitResponseStatus() {
        exchange.getResponse().setStatusCode(HttpStatus.CREATED);

        when(chain.filter(exchange)).thenReturn(Mono.empty());

        StepVerifier.create(filter.filter(exchange, chain))
                .verifyComplete();

        assertThat(exchange.getResponse().getStatusCode())
                .isEqualTo(HttpStatus.CREATED);
    }

    @Test
    void shouldPropagateExecutionError() {
        var exception = new IllegalStateException(ERROR_MESSAGE);

        when(chain.filter(exchange)).thenReturn(Mono.error(exception));

        StepVerifier.create(filter.filter(exchange, chain))
                .expectErrorMatches(error -> error == exception)
                .verify();
    }

    @Test
    void shouldHandleRequestCancellation() {
        when(chain.filter(exchange)).thenReturn(Mono.never());

        StepVerifier.create(filter.filter(exchange, chain))
                .thenCancel()
                .verify();

        assertThat(LoggingContext.getContext()).isEmpty();
    }

    @Test
    void shouldRestorePreviousContext() {
        LoggingContext.put(CORRELATION_ID, CORRELATION_VALUE);

        var previousContext = LoggingContext.getContext();

        when(chain.filter(exchange)).thenReturn(Mono.empty());

        StepVerifier.create(filter.filter(exchange, chain))
                .verifyComplete();

        assertThat(LoggingContext.getContext())
                .isEqualTo(previousContext);
    }

    @Test
    void shouldNotLeakRequestContext() {
        when(chain.filter(exchange)).thenReturn(Mono.empty());

        StepVerifier.create(filter.filter(exchange, chain)
                        .contextWrite(context -> context.put(CORRELATION_ID, CORRELATION_VALUE)))
                .verifyComplete();

        assertThat(LoggingContext.get(CORRELATION_ID)).isNull();
        assertThat(LoggingContext.get(HTTP_METHOD)).isNull();
        assertThat(LoggingContext.get(HTTP_PATH)).isNull();
        assertThat(LoggingContext.get(HTTP_STATUS)).isNull();
        assertThat(LoggingContext.get(DURATION_MS)).isNull();
    }

    @Test
    void shouldRestoreContextWhenExceptionOccurs() {
        LoggingContext.put(CORRELATION_ID, CORRELATION_VALUE);

        var previousContext = LoggingContext.getContext();

        when(chain.filter(exchange))
                .thenReturn(Mono.error(new IllegalStateException(ERROR_MESSAGE)));

        StepVerifier.create(filter.filter(exchange, chain))
                .expectError(IllegalStateException.class)
                .verify();

        assertThat(LoggingContext.getContext())
                .isEqualTo(previousContext);
    }
}
