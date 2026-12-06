package com.diadsimulation.observability.filter;

import com.diadsimulation.observability.logging.LoggingContext;
import com.diadsimulation.observability.tracing.CorrelationIdGenerator;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import static com.diadsimulation.observability.constants.LoggingConstants.CORRELATION_ID;
import static com.diadsimulation.observability.constants.LoggingConstants.TRACE_ID;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CorrelationIdFilterTest {

    private static final String HEADER_NAME = "X-Correlation-ID";
    private static final String CUSTOM_HEADER_NAME = "X-Request-ID";
    private static final String VALID_CORRELATION_ID = "correlation-123";
    private static final String INVALID_CORRELATION_ID = "invalid@id";
    private static final String PREVIOUS_CORRELATION_ID = "previous-123";
    private static final String TRACE_VALUE = "trace-456";
    private static final String ERROR_MESSAGE = "Unexpected error";

    private final CorrelationIdGenerator generator = new CorrelationIdGenerator();
    private final CorrelationIdFilter filter = new CorrelationIdFilter(generator, HEADER_NAME);

    private final MockHttpServletRequest request = new MockHttpServletRequest();
    private final MockHttpServletResponse response = new MockHttpServletResponse();

    @AfterEach
    void tearDown() {
        LoggingContext.clear();
    }

    @Test
    void shouldPreserveReceivedCorrelationId() throws Exception {
        request.addHeader(HEADER_NAME, VALID_CORRELATION_ID);

        filter.doFilter(request, response, (req, res) -> {
            assertThat(LoggingContext.get(CORRELATION_ID))
                    .isEqualTo(VALID_CORRELATION_ID);
        });

        assertThat(response.getHeader(HEADER_NAME))
                .isEqualTo(VALID_CORRELATION_ID);
    }

    @Test
    void shouldGenerateCorrelationIdWhenHeaderIsMissing() throws Exception {
        filter.doFilter(request, response, (req, res) -> {
            var correlationId = LoggingContext.get(CORRELATION_ID);

            assertThat(generator.isValid(correlationId)).isTrue();
            assertThat(response.getHeader(HEADER_NAME)).isEqualTo(correlationId);
        });

        assertThat(response.getHeader(HEADER_NAME)).isNotBlank();
    }

    @Test
    void shouldReplaceInvalidCorrelationId() throws Exception {
        request.addHeader(HEADER_NAME, INVALID_CORRELATION_ID);

        filter.doFilter(request, response, (req, res) -> {
            var correlationId = LoggingContext.get(CORRELATION_ID);

            assertThat(generator.isValid(correlationId)).isTrue();
            assertThat(correlationId).isNotEqualTo(INVALID_CORRELATION_ID);
        });

        assertThat(response.getHeader(HEADER_NAME))
                .isNotEqualTo(INVALID_CORRELATION_ID);
    }

    @Test
    void shouldClearContextAfterRequest() throws Exception {
        filter.doFilter(request, response, (req, res) -> {
            assertThat(LoggingContext.get(CORRELATION_ID)).isNotNull();
        });

        assertThat(LoggingContext.getContext()).isEmpty();
    }

    @Test
    void shouldRestorePreviousContext() throws Exception {
        LoggingContext.put(CORRELATION_ID, PREVIOUS_CORRELATION_ID);
        LoggingContext.put(TRACE_ID, TRACE_VALUE);

        request.addHeader(HEADER_NAME, VALID_CORRELATION_ID);

        filter.doFilter(request, response, (req, res) -> {
            assertThat(LoggingContext.get(CORRELATION_ID))
                    .isEqualTo(VALID_CORRELATION_ID);

            assertThat(LoggingContext.get(TRACE_ID))
                    .isEqualTo(TRACE_VALUE);
        });

        assertThat(LoggingContext.getContext())
                .containsEntry(CORRELATION_ID, PREVIOUS_CORRELATION_ID)
                .containsEntry(TRACE_ID, TRACE_VALUE)
                .hasSize(2);
    }

    @Test
    void shouldRestoreContextWhenExceptionOccurs() {
        LoggingContext.put(CORRELATION_ID, PREVIOUS_CORRELATION_ID);

        FilterChain filterChain = (req, res) -> {
            throw new ServletException(ERROR_MESSAGE);
        };

        assertThatThrownBy(() -> filter.doFilter(request, response, filterChain))
                .isInstanceOf(ServletException.class)
                .hasMessage(ERROR_MESSAGE);

        assertThat(LoggingContext.get(CORRELATION_ID))
                .isEqualTo(PREVIOUS_CORRELATION_ID);
    }

    @Test
    void shouldSupportCustomHeaderName() throws Exception {
        var customFilter = new CorrelationIdFilter(generator, CUSTOM_HEADER_NAME);

        request.addHeader(CUSTOM_HEADER_NAME, VALID_CORRELATION_ID);

        customFilter.doFilter(request, response, (req, res) -> {
            assertThat(LoggingContext.get(CORRELATION_ID))
                    .isEqualTo(VALID_CORRELATION_ID);
        });

        assertThat(response.getHeader(CUSTOM_HEADER_NAME))
                .isEqualTo(VALID_CORRELATION_ID);

        assertThat(response.getHeader(HEADER_NAME)).isNull();
    }
}
