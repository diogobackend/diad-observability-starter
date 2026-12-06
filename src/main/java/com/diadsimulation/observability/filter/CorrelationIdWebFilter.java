package com.diadsimulation.observability.filter;

import com.diadsimulation.observability.tracing.CorrelationIdGenerator;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

import static com.diadsimulation.observability.constants.LoggingConstants.CORRELATION_ID;

public final class CorrelationIdWebFilter implements WebFilter {

    private final CorrelationIdGenerator generator;
    private final String headerName;

    public CorrelationIdWebFilter(
            CorrelationIdGenerator generator,
            String headerName
    ) {
        this.generator = generator;
        this.headerName = headerName;
    }

    @Override
    public Mono<Void> filter(
            ServerWebExchange exchange,
            WebFilterChain chain
    ) {
        var receivedId = exchange.getRequest()
                .getHeaders()
                .getFirst(headerName);

        var correlationId = generator.resolve(receivedId);

        exchange.getResponse()
                .getHeaders()
                .set(headerName, correlationId);

        return chain.filter(exchange)
                .contextWrite(context -> context.put(CORRELATION_ID, correlationId));
    }
}
