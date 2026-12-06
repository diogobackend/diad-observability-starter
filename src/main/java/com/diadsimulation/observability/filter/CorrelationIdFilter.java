package com.diadsimulation.observability.filter;

import com.diadsimulation.observability.logging.LoggingContext;
import com.diadsimulation.observability.tracing.CorrelationIdGenerator;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

import static com.diadsimulation.observability.constants.LoggingConstants.CORRELATION_ID;

public final class CorrelationIdFilter extends OncePerRequestFilter {

    private final CorrelationIdGenerator generator;
    private final String headerName;

    public CorrelationIdFilter(
            CorrelationIdGenerator generator,
            String headerName
    ) {
        this.generator = generator;
        this.headerName = headerName;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        var previousContext = LoggingContext.getContext();
        var correlationId = generator.resolve(request.getHeader(headerName));

        try {
            LoggingContext.put(CORRELATION_ID, correlationId);
            response.setHeader(headerName, correlationId);

            filterChain.doFilter(request, response);
        } finally {
            LoggingContext.restore(previousContext);
        }
    }
}
