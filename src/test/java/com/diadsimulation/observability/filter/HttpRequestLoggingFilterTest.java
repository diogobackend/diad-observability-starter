package com.diadsimulation.observability.filter;

import com.diadsimulation.observability.logging.LoggingContext;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import java.io.IOException;

import static com.diadsimulation.observability.constants.LoggingConstants.CORRELATION_ID;
import static com.diadsimulation.observability.constants.LoggingConstants.HTTP_METHOD;
import static com.diadsimulation.observability.constants.LoggingConstants.HTTP_PATH;
import static com.diadsimulation.observability.constants.LoggingConstants.HTTP_STATUS;
import static com.diadsimulation.observability.constants.LoggingConstants.DURATION_MS;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.doThrow;

class HttpRequestLoggingFilterTest {

    private static final String REQUEST_METHOD = "GET";
    private static final String REQUEST_PATH = "/api/candidates";
    private static final String CORRELATION_VALUE = "correlation-123";
    private static final String ERROR_MESSAGE = "Request execution failed";

    private final HttpRequestLoggingFilter filter = new HttpRequestLoggingFilter();

    private final MockHttpServletRequest request =
            new MockHttpServletRequest(REQUEST_METHOD, REQUEST_PATH);

    private final MockHttpServletResponse response =
            new MockHttpServletResponse();

    private final FilterChain filterChain = mock(FilterChain.class);

    @AfterEach
    void tearDown() {
        LoggingContext.clear();
    }

    @Test
    void shouldExecuteFilterChain() throws ServletException, IOException {
        filter.doFilter(request, response, filterChain);

        verify(filterChain).doFilter(request, response);
    }

    @Test
    void shouldPopulateRequestContext() throws ServletException, IOException {
        filter.doFilter(request, response, (req, res) -> validateRequestContext());
    }

    @Test
    void shouldRestorePreviousContext() throws ServletException, IOException {
        LoggingContext.put(CORRELATION_ID, CORRELATION_VALUE);

        var previousContext = LoggingContext.getContext();

        filter.doFilter(request, response, filterChain);

        assertThat(LoggingContext.getContext()).isEqualTo(previousContext);
    }

    @Test
    void shouldClearRequestContextAfterExecution() throws ServletException, IOException {
        filter.doFilter(request, response, filterChain);

        assertThat(LoggingContext.get(HTTP_METHOD)).isNull();
        assertThat(LoggingContext.get(HTTP_PATH)).isNull();
        assertThat(LoggingContext.get(HTTP_STATUS)).isNull();
        assertThat(LoggingContext.get(DURATION_MS)).isNull();
    }

    @Test
    void shouldPropagateServletException() throws ServletException, IOException {
        var exception = new ServletException(ERROR_MESSAGE);

        doThrow(exception).when(filterChain).doFilter(request, response);

        assertThatThrownBy(() -> filter.doFilter(request, response, filterChain))
                .isSameAs(exception);
    }

    @Test
    void shouldPropagateIOException() throws ServletException, IOException {
        var exception = new IOException(ERROR_MESSAGE);

        doThrow(exception).when(filterChain).doFilter(request, response);

        assertThatThrownBy(() -> filter.doFilter(request, response, filterChain))
                .isSameAs(exception);
    }

    @Test
    void shouldPropagateRuntimeException() throws ServletException, IOException {
        var exception = new IllegalStateException(ERROR_MESSAGE);

        doThrow(exception).when(filterChain).doFilter(request, response);

        assertThatThrownBy(() -> filter.doFilter(request, response, filterChain))
                .isSameAs(exception);
    }

    @Test
    void shouldRestoreContextWhenExceptionOccurs() throws ServletException, IOException {
        LoggingContext.put(CORRELATION_ID, CORRELATION_VALUE);

        var previousContext = LoggingContext.getContext();

        doThrow(new ServletException(ERROR_MESSAGE))
                .when(filterChain).doFilter(request, response);

        assertThatThrownBy(() -> filter.doFilter(request, response, filterChain))
                .isInstanceOf(ServletException.class);

        assertThat(LoggingContext.getContext()).isEqualTo(previousContext);
    }

    private void validateRequestContext() {
        assertThat(LoggingContext.get(HTTP_METHOD)).isEqualTo(REQUEST_METHOD);
        assertThat(LoggingContext.get(HTTP_PATH)).isEqualTo(REQUEST_PATH);
    }
}
