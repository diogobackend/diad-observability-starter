package com.diadsimulation.observability.logging;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import java.util.Map;
import static com.diadsimulation.observability.constants.LoggingConstants.CORRELATION_ID;
import static com.diadsimulation.observability.constants.LoggingConstants.TRACE_ID;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class LoggingContextTest {

    private static final String CORRELATION_VALUE = "correlation-123";
    private static final String TRACE_VALUE = "trace-456";

    @AfterEach
    void tearDown() {
        LoggingContext.clear();
    }

    @Test
    void shouldStoreValue() {
        LoggingContext.put(CORRELATION_ID, CORRELATION_VALUE);

        assertThat(LoggingContext.get(CORRELATION_ID))
                .isEqualTo(CORRELATION_VALUE);
    }

    @Test
    void shouldReturnNullWhenKeyDoesNotExist() {
        assertThat(LoggingContext.get(CORRELATION_ID)).isNull();
    }

    @Test
    void shouldRemoveValue() {
        LoggingContext.put(CORRELATION_ID, CORRELATION_VALUE);

        LoggingContext.remove(CORRELATION_ID);

        assertThat(LoggingContext.get(CORRELATION_ID)).isNull();
    }

    @Test
    void shouldReturnContext() {
        LoggingContext.put(CORRELATION_ID, CORRELATION_VALUE);
        LoggingContext.put(TRACE_ID, TRACE_VALUE);

        assertThat(LoggingContext.getContext())
                .containsEntry(CORRELATION_ID, CORRELATION_VALUE)
                .containsEntry(TRACE_ID, TRACE_VALUE)
                .hasSize(2);
    }

    @Test
    void shouldReturnEmptyContext() {
        assertThat(LoggingContext.getContext()).isEmpty();
    }

    @Test
    void shouldReturnImmutableContext() {
        LoggingContext.put(CORRELATION_ID, CORRELATION_VALUE);

        var context = LoggingContext.getContext();

        assertThatThrownBy(() -> context.put(TRACE_ID, TRACE_VALUE))
                .isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void shouldRestoreContext() {
        var context = Map.of(CORRELATION_ID, CORRELATION_VALUE);

        LoggingContext.restore(context);

        assertThat(LoggingContext.getContext()).isEqualTo(context);
    }

    @Test
    void shouldReplaceExistingContext() {
        LoggingContext.put(TRACE_ID, TRACE_VALUE);

        LoggingContext.restore(Map.of(CORRELATION_ID, CORRELATION_VALUE));

        assertThat(LoggingContext.getContext())
                .containsOnlyKeys(CORRELATION_ID)
                .containsEntry(CORRELATION_ID, CORRELATION_VALUE);
    }

    @Test
    void shouldClearContextWhenRestoringNull() {
        LoggingContext.put(CORRELATION_ID, CORRELATION_VALUE);

        LoggingContext.restore(null);

        assertThat(LoggingContext.getContext()).isEmpty();
    }

    @Test
    void shouldClearContextWhenRestoringEmptyMap() {
        LoggingContext.put(CORRELATION_ID, CORRELATION_VALUE);

        LoggingContext.restore(Map.of());

        assertThat(LoggingContext.getContext()).isEmpty();
    }

    @Test
    void shouldClearContext() {
        LoggingContext.put(CORRELATION_ID, CORRELATION_VALUE);
        LoggingContext.put(TRACE_ID, TRACE_VALUE);

        LoggingContext.clear();

        assertThat(LoggingContext.getContext()).isEmpty();
    }
}
