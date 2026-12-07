package com.diadsimulation.observability.filter;

import com.diadsimulation.observability.logging.LoggingContext;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

import static com.diadsimulation.observability.constants.LoggingConstants.DURATION_MS;
import static com.diadsimulation.observability.constants.LoggingConstants.HTTP_METHOD;
import static com.diadsimulation.observability.constants.LoggingConstants.HTTP_PATH;
import static com.diadsimulation.observability.constants.LoggingConstants.HTTP_STATUS;

public final class HttpRequestLoggingFilter extends OncePerRequestFilter {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(HttpRequestLoggingFilter.class);

    private static final String REQUEST_COMPLETED = "HTTP request completed";
    private static final String REQUEST_FAILED = "HTTP request failed";

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        var previousContext = LoggingContext.getContext();
        var startTime = System.nanoTime();

        try {
            LoggingContext.put(HTTP_METHOD, request.getMethod());
            LoggingContext.put(HTTP_PATH, request.getRequestURI());

            filterChain.doFilter(request, response);

            populateResponseContext(response.getStatus(), startTime);

            LOGGER.info(REQUEST_COMPLETED);
        } catch (ServletException | IOException | RuntimeException exception) {
            var status = Math.max(
                    response.getStatus(),
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR
            );

            populateResponseContext(status, startTime);

            LOGGER.error(REQUEST_FAILED);

            throw exception;
        } finally {
            LoggingContext.restore(previousContext);
        }
    }

    private void populateResponseContext(int status, long startTime) {
        var duration = TimeUnit.NANOSECONDS.toMillis(
                System.nanoTime() - startTime
        );

        LoggingContext.put(HTTP_STATUS, String.valueOf(status));
        LoggingContext.put(DURATION_MS, String.valueOf(duration));
    }
}
