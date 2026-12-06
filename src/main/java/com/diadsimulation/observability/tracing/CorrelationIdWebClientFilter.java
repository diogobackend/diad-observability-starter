package com.diadsimulation.observability.tracing;

import org.springframework.web.reactive.function.client.ClientRequest;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.ExchangeFilterFunction;
import org.springframework.web.reactive.function.client.ExchangeFunction;
import reactor.core.publisher.Mono;

import static com.diadsimulation.observability.constants.LoggingConstants.CORRELATION_ID;

public final class CorrelationIdWebClientFilter implements ExchangeFilterFunction {

    private final String headerName;

    public CorrelationIdWebClientFilter(String headerName) {
        this.headerName = headerName;
    }

    @Override
    public Mono<ClientResponse> filter(
            ClientRequest request,
            ExchangeFunction next
    ) {
        return Mono.deferContextual(context -> {
            String correlationId = context.getOrDefault(CORRELATION_ID, "");

            if (correlationId.isBlank()) {
                return next.exchange(request);
            }

            var updatedRequest = ClientRequest.from(request)
                    .headers(headers -> headers.set(headerName, correlationId))
                    .build();

            return next.exchange(updatedRequest);
        });
    }
}
