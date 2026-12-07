package com.diadsimulation.observability.filter;

import com.diadsimulation.observability.logging.LoggingContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;
import reactor.core.publisher.SignalType;
import reactor.util.context.ContextView;

import java.util.concurrent.TimeUnit;

import static com.diadsimulation.observability.constants.LoggingConstants.CORRELATION_ID;
import static com.diadsimulation.observability.constants.LoggingConstants.DURATION_MS;
import static com.diadsimulation.observability.constants.LoggingConstants.HTTP_METHOD;
import static com.diadsimulation.observability.constants.LoggingConstants.HTTP_PATH;
import static com.diadsimulation.observability.constants.LoggingConstants.HTTP_STATUS;

public final class HttpRequestLoggingWebFilter implements WebFilter {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(HttpRequestLoggingWebFilter.class);

    private static final String REQUEST_COMPLETED = "HTTP request completed";
    private static final String REQUEST_FAILED = "HTTP request failed";
    private static final String REQUEST_CANCELLED = "HTTP request cancelled";

    private static final int DEFAULT_STATUS = 200;
    private static final int ERROR_STATUS = 500;

    @Override
    public Mono<Void> filter(
            ServerWebExchange exchange,
            WebFilterChain chain
    ) {
        return Mono.deferContextual(context -> execute(exchange, chain, context));
    }

    private Mono<Void> execute(
            ServerWebExchange exchange,
            WebFilterChain chain,
            ContextView context
    ) {
        var startTime = System.nanoTime();

        return Mono.defer(() -> chain.filter(exchange))
                .doFinally(signal -> logRequest(exchange, context, startTime, signal));
    }

    private void logRequest(
            ServerWebExchange exchange,
            ContextView context,
            long startTime,
            SignalType signal
    ) {
        var previousContext = LoggingContext.getContext();

        try {
            populateRequestContext(exchange, context, startTime, signal);

            logResult(signal);
        } finally {
            LoggingContext.restore(previousContext);
        }
    }

    private void populateRequestContext(
            ServerWebExchange exchange,
            ContextView context,
            long startTime,
            SignalType signal
    ) {
        var request = exchange.getRequest();
        var duration = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startTime);

        LoggingContext.remove(CORRELATION_ID);
        LoggingContext.remove(HTTP_STATUS);

        context.<String>getOrEmpty(CORRELATION_ID)
                .ifPresent(value -> LoggingContext.put(CORRELATION_ID, value));

        LoggingContext.put(HTTP_METHOD, request.getMethod().name());
        LoggingContext.put(HTTP_PATH, request.getURI().getRawPath());
        LoggingContext.put(DURATION_MS, String.valueOf(duration));

        if (signal != SignalType.CANCEL) {
            LoggingContext.put(HTTP_STATUS, String.valueOf(resolveStatus(exchange, signal)));
        }
    }

    private int resolveStatus(
            ServerWebExchange exchange,
            SignalType signal
    ) {
        var status = exchange.getResponse().getStatusCode();

        if (exchange.getResponse().isCommitted() && status != null) {
            return status.value();
        }

        if (signal == SignalType.ON_ERROR) {
            return ERROR_STATUS;
        }

        return status != null ? status.value() : DEFAULT_STATUS;
    }

    private void logResult(SignalType signal) {
        switch (signal) {
            case ON_ERROR -> LOGGER.error(REQUEST_FAILED);
            case CANCEL -> LOGGER.warn(REQUEST_CANCELLED);
            default -> LOGGER.info(REQUEST_COMPLETED);
        }
    }
}
