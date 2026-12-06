package com.diadsimulation.observability.tracing;

import com.diadsimulation.observability.logging.LoggingContext;
import feign.RequestTemplate;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static com.diadsimulation.observability.constants.LoggingConstants.CORRELATION_ID;
import static org.assertj.core.api.Assertions.assertThat;

class CorrelationIdFeignInterceptorTest {

    private static final String HEADER_NAME = "X-Correlation-ID";
    private static final String CUSTOM_HEADER_NAME = "X-Request-ID";
    private static final String CORRELATION_VALUE = "correlation-123";
    private static final String PREVIOUS_HEADER_VALUE = "previous-456";
    private static final String BLANK_VALUE = " ";

    private final RequestTemplate template = new RequestTemplate();

    private final CorrelationIdFeignInterceptor interceptor =
            new CorrelationIdFeignInterceptor(HEADER_NAME);

    @AfterEach
    void tearDown() {
        LoggingContext.clear();
    }

    @Test
    void shouldPropagateCorrelationId() {
        LoggingContext.put(CORRELATION_ID, CORRELATION_VALUE);

        interceptor.apply(template);

        assertThat(template.headers().get(HEADER_NAME))
                .containsExactly(CORRELATION_VALUE);
    }

    @Test
    void shouldNotPropagateMissingCorrelationId() {
        interceptor.apply(template);

        assertThat(template.headers())
                .doesNotContainKey(HEADER_NAME);
    }

    @Test
    void shouldNotPropagateBlankCorrelationId() {
        LoggingContext.put(CORRELATION_ID, BLANK_VALUE);

        interceptor.apply(template);

        assertThat(template.headers())
                .doesNotContainKey(HEADER_NAME);
    }

    @Test
    void shouldReplaceExistingCorrelationHeader() {
        LoggingContext.put(CORRELATION_ID, CORRELATION_VALUE);

        template.header(HEADER_NAME, PREVIOUS_HEADER_VALUE);

        interceptor.apply(template);

        assertThat(template.headers().get(HEADER_NAME))
                .containsExactly(CORRELATION_VALUE);
    }

    @Test
    void shouldSupportCustomHeaderName() {
        var customInterceptor =
                new CorrelationIdFeignInterceptor(CUSTOM_HEADER_NAME);

        LoggingContext.put(CORRELATION_ID, CORRELATION_VALUE);

        customInterceptor.apply(template);

        assertThat(template.headers().get(CUSTOM_HEADER_NAME))
                .containsExactly(CORRELATION_VALUE);

        assertThat(template.headers())
                .doesNotContainKey(HEADER_NAME);
    }

    @Test
    void shouldPreserveExistingHeaderWhenContextIsEmpty() {
        template.header(HEADER_NAME, PREVIOUS_HEADER_VALUE);

        interceptor.apply(template);

        assertThat(template.headers().get(HEADER_NAME))
                .containsExactly(PREVIOUS_HEADER_VALUE);
    }
}
