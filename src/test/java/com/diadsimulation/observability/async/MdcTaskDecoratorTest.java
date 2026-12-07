package com.diadsimulation.observability.async;

import com.diadsimulation.observability.logging.LoggingContext;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static com.diadsimulation.observability.constants.LoggingConstants.CORRELATION_ID;
import static com.diadsimulation.observability.constants.LoggingConstants.TRACE_ID;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MdcTaskDecoratorTest {

    private static final String CORRELATION_VALUE = "correlation-123";
    private static final String TRACE_VALUE = "trace-123";
    private static final String PREVIOUS_VALUE = "previous-context";
    private static final String ERROR_MESSAGE = "Task execution failed";
    private static final long TIMEOUT_SECONDS = 5L;

    private final MdcTaskDecorator decorator = new MdcTaskDecorator();

    @AfterEach
    void tearDown() {
        LoggingContext.clear();
    }

    @Test
    void shouldPropagateCorrelationId() {
        LoggingContext.put(CORRELATION_ID, CORRELATION_VALUE);

        var task = decorator.decorate(this::validateCorrelationContext);

        LoggingContext.clear();

        task.run();

        assertThat(LoggingContext.getContext()).isEmpty();
    }

    @Test
    void shouldPropagateAllContextValues() {
        LoggingContext.put(CORRELATION_ID, CORRELATION_VALUE);
        LoggingContext.put(TRACE_ID, TRACE_VALUE);

        var task = decorator.decorate(this::validateCompleteContext);

        LoggingContext.clear();

        task.run();

        assertThat(LoggingContext.getContext()).isEmpty();
    }

    @Test
    void shouldRestorePreviousContext() {
        LoggingContext.put(CORRELATION_ID, CORRELATION_VALUE);

        var task = decorator.decorate(this::validateCorrelationContext);

        LoggingContext.put(CORRELATION_ID, PREVIOUS_VALUE);

        task.run();

        assertThat(LoggingContext.get(CORRELATION_ID))
                .isEqualTo(PREVIOUS_VALUE);
    }

    @Test
    void shouldClearContextAfterExecution() {
        LoggingContext.put(CORRELATION_ID, CORRELATION_VALUE);

        var task = decorator.decorate(this::validateCorrelationContext);

        LoggingContext.clear();

        task.run();

        assertThat(LoggingContext.getContext()).isEmpty();
    }

    @Test
    void shouldPropagateException() {
        var task = decorator.decorate(this::failTask);

        assertThatThrownBy(task::run)
                .isInstanceOf(IllegalStateException.class)
                .hasMessage(ERROR_MESSAGE);
    }

    @Test
    void shouldRestoreContextWhenExceptionOccurs() {
        LoggingContext.put(CORRELATION_ID, CORRELATION_VALUE);

        var task = decorator.decorate(this::failTask);

        LoggingContext.put(CORRELATION_ID, PREVIOUS_VALUE);

        assertThatThrownBy(task::run)
                .isInstanceOf(IllegalStateException.class);

        assertThat(LoggingContext.get(CORRELATION_ID))
                .isEqualTo(PREVIOUS_VALUE);
    }

    @Test
    void shouldHandleEmptyCapturedContext() {
        var task = decorator.decorate(this::validateEmptyContext);

        LoggingContext.put(CORRELATION_ID, PREVIOUS_VALUE);

        task.run();

        assertThat(LoggingContext.get(CORRELATION_ID))
                .isEqualTo(PREVIOUS_VALUE);
    }

    @Test
    void shouldPropagateContextAcrossThreads() throws Exception {
        LoggingContext.put(CORRELATION_ID, CORRELATION_VALUE);

        var task = decorator.decorate(this::validateCorrelationContext);

        try (var executor = Executors.newSingleThreadExecutor()) {
            executor.submit(task).get(TIMEOUT_SECONDS, TimeUnit.SECONDS);

            var remainingContext = executor.submit(LoggingContext::getContext)
                    .get(TIMEOUT_SECONDS, TimeUnit.SECONDS);

            assertThat(remainingContext).isEmpty();
        }

        assertThat(LoggingContext.get(CORRELATION_ID))
                .isEqualTo(CORRELATION_VALUE);
    }

    private void validateCorrelationContext() {
        assertThat(LoggingContext.get(CORRELATION_ID))
                .isEqualTo(CORRELATION_VALUE);
    }

    private void validateCompleteContext() {
        validateCorrelationContext();

        assertThat(LoggingContext.get(TRACE_ID))
                .isEqualTo(TRACE_VALUE);
    }

    private void validateEmptyContext() {
        assertThat(LoggingContext.getContext()).isEmpty();
    }

    private void failTask() {
        throw new IllegalStateException(ERROR_MESSAGE);
    }
}
