package com.diadsimulation.observability.tracing;

import com.diadsimulation.observability.logging.LoggingContext;
import org.springframework.http.HttpRequest;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.ClientHttpResponse;

import java.io.IOException;

import static com.diadsimulation.observability.constants.LoggingConstants.CORRELATION_ID;

public final class CorrelationIdInterceptor implements ClientHttpRequestInterceptor {

    private final String headerName;

    public CorrelationIdInterceptor(String headerName) {
        this.headerName = headerName;
    }

    @Override
    public ClientHttpResponse intercept(
            HttpRequest request,
            byte[] body,
            ClientHttpRequestExecution execution
    ) throws IOException {
        var correlationId = LoggingContext.get(CORRELATION_ID);

        if (correlationId != null && !correlationId.isBlank()) {
            request.getHeaders().set(headerName, correlationId);
        }

        return execution.execute(request, body);
    }
}
