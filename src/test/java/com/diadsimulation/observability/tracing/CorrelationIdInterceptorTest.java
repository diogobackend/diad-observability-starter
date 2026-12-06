package com.diadsimulation.observability.tracing;

import com.diadsimulation.observability.logging.LoggingContext;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpRequest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.http.client.ClientHttpResponse;
import java.io.IOException;
import static com.diadsimulation.observability.constants.LoggingConstants.CORRELATION_ID;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CorrelationIdInterceptorTest {

    private static final String HEADER_NAME = "X-Correlation-ID";
    private static final String CUSTOM_HEADER_NAME = "X-Request-ID";
    private static final String CORRELATION_VALUE = "correlation-123";
    private static final String PREVIOUS_HEADER_VALUE = "previous-456";
    private static final String BLANK_VALUE = " ";
    private static final String ERROR_MESSAGE = "HTTP communication failed";

    private final HttpRequest request = mock(HttpRequest.class);
    private final ClientHttpRequestExecution execution = mock(ClientHttpRequestExecution.class);
    private final ClientHttpResponse response = mock(ClientHttpResponse.class);

    private final HttpHeaders headers = new HttpHeaders();
    private final byte[] body = new byte[0];

    private final CorrelationIdInterceptor interceptor =
            new CorrelationIdInterceptor(HEADER_NAME);

    @AfterEach
    void tearDown() {
        LoggingContext.clear();
    }

    @Test
    void shouldPropagateCorrelationId() throws IOException {
        LoggingContext.put(CORRELATION_ID, CORRELATION_VALUE);

        when(request.getHeaders()).thenReturn(headers);
        when(execution.execute(request, body)).thenReturn(response);

        var result = interceptor.intercept(request, body, execution);

        assertThat(headers.getFirst(HEADER_NAME))
                .isEqualTo(CORRELATION_VALUE);

        assertThat(result).isSameAs(response);

        verify(execution).execute(request, body);
    }

    @Test
    void shouldExecuteRequestWithoutCorrelationId() throws IOException {
        when(execution.execute(request, body)).thenReturn(response);

        var result = interceptor.intercept(request, body, execution);

        assertThat(headers.containsHeader(HEADER_NAME)).isFalse();
        assertThat(result).isSameAs(response);

        verify(execution).execute(request, body);
    }

    @Test
    void shouldNotPropagateBlankCorrelationId() throws IOException {
        LoggingContext.put(CORRELATION_ID, BLANK_VALUE);

        when(execution.execute(request, body)).thenReturn(response);

        var result = interceptor.intercept(request, body, execution);

        assertThat(headers.containsHeader(HEADER_NAME)).isFalse();
        assertThat(result).isSameAs(response);

        verify(execution).execute(request, body);
    }

    @Test
    void shouldReplaceExistingCorrelationHeader() throws IOException {
        LoggingContext.put(CORRELATION_ID, CORRELATION_VALUE);
        headers.set(HEADER_NAME, PREVIOUS_HEADER_VALUE);

        when(request.getHeaders()).thenReturn(headers);
        when(execution.execute(request, body)).thenReturn(response);

        interceptor.intercept(request, body, execution);

        assertThat(headers.get(HEADER_NAME))
                .containsExactly(CORRELATION_VALUE);
    }

    @Test
    void shouldSupportCustomHeaderName() throws IOException {
        var customInterceptor = new CorrelationIdInterceptor(CUSTOM_HEADER_NAME);

        LoggingContext.put(CORRELATION_ID, CORRELATION_VALUE);

        when(request.getHeaders()).thenReturn(headers);
        when(execution.execute(request, body)).thenReturn(response);

        customInterceptor.intercept(request, body, execution);

        assertThat(headers.getFirst(CUSTOM_HEADER_NAME))
                .isEqualTo(CORRELATION_VALUE);

        assertThat(headers.containsHeader(HEADER_NAME)).isFalse();
    }

    @Test
    void shouldPropagateExecutionException() throws IOException {
        when(execution.execute(request, body))
                .thenThrow(new IOException(ERROR_MESSAGE));

        assertThatThrownBy(() -> interceptor.intercept(request, body, execution))
                .isInstanceOf(IOException.class)
                .hasMessage(ERROR_MESSAGE);
    }
}
