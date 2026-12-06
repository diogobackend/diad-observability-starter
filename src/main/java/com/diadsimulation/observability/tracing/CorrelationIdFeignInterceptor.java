package com.diadsimulation.observability.tracing;

import com.diadsimulation.observability.logging.LoggingContext;
import feign.RequestInterceptor;
import feign.RequestTemplate;

import static com.diadsimulation.observability.constants.LoggingConstants.CORRELATION_ID;

public final class CorrelationIdFeignInterceptor implements RequestInterceptor {

    private final String headerName;

    public CorrelationIdFeignInterceptor(String headerName) {
        this.headerName = headerName;
    }

    @Override
    public void apply(RequestTemplate template) {
        var correlationId = LoggingContext.get(CORRELATION_ID);

        if (correlationId == null || correlationId.isBlank()) {
            return;
        }

        template.removeHeader(headerName);
        template.header(headerName, correlationId);
    }
}
