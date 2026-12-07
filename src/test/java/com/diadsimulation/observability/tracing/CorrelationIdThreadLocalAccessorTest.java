package com.diadsimulation.observability.tracing;

import com.diadsimulation.observability.logging.LoggingContext;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static com.diadsimulation.observability.constants.LoggingConstants.CORRELATION_ID;
import static com.diadsimulation.observability.constants.LoggingConstants.TRACE_ID;
import static org.assertj.core.api.Assertions.assertThat;

class CorrelationIdThreadLocalAccessorTest {

    private static final String CORRELATION_VALUE = "correlation-123";
    private static final String PREVIOUS_VALUE = "correlation-456";
    private static final String TRACE_VALUE = "trace-789";

    private final CorrelationIdThreadLocalAccessor accessor =
            new CorrelationIdThreadLocalAccessor();

    @AfterEach
    void tearDown() {
        LoggingContext.clear();
    }

    @Test
    void shouldReturnCorrelationIdKey() {
        assertThat(accessor.key()).isEqualTo(CORRELATION_ID);
    }

    @Test
    void shouldRetrieveCorrelationIdFromContext() {
        LoggingContext.put(CORRELATION_ID, CORRELATION_VALUE);

        assertThat(accessor.getValue()).isEqualTo(CORRELATION_VALUE);
    }

    @Test
    void shouldReturnNullWhenCorrelationIdIsMissing() {
        assertThat(accessor.getValue()).isNull();
    }

    @Test
    void shouldSetCorrelationIdInContext() {
        accessor.setValue(CORRELATION_VALUE);

        assertThat(LoggingContext.get(CORRELATION_ID))
                .isEqualTo(CORRELATION_VALUE);
    }

    @Test
    void shouldReplaceExistingCorrelationId() {
        LoggingContext.put(CORRELATION_ID, PREVIOUS_VALUE);

        accessor.setValue(CORRELATION_VALUE);

        assertThat(LoggingContext.get(CORRELATION_ID))
                .isEqualTo(CORRELATION_VALUE);
    }

    @Test
    void shouldRemoveCorrelationIdFromContext() {
        LoggingContext.put(CORRELATION_ID, CORRELATION_VALUE);

        accessor.setValue();

        assertThat(LoggingContext.get(CORRELATION_ID)).isNull();
    }

    @Test
    void shouldPreserveOtherContextValuesWhenSettingCorrelationId() {
        LoggingContext.put(TRACE_ID, TRACE_VALUE);

        accessor.setValue(CORRELATION_VALUE);

        assertThat(LoggingContext.get(TRACE_ID))
                .isEqualTo(TRACE_VALUE);
    }

    @Test
    void shouldPreserveOtherContextValuesWhenRemovingCorrelationId() {
        LoggingContext.put(CORRELATION_ID, CORRELATION_VALUE);
        LoggingContext.put(TRACE_ID, TRACE_VALUE);

        accessor.setValue();

        assertThat(LoggingContext.get(CORRELATION_ID)).isNull();
        assertThat(LoggingContext.get(TRACE_ID)).isEqualTo(TRACE_VALUE);
    }
}
