package com.diadsimulation.observability.tracing;

import com.diadsimulation.observability.logging.LoggingContext;
import io.micrometer.context.ThreadLocalAccessor;

import static com.diadsimulation.observability.constants.LoggingConstants.CORRELATION_ID;

public final class CorrelationIdThreadLocalAccessor implements ThreadLocalAccessor<String> {

    @Override
    public Object key() {
        return CORRELATION_ID;
    }

    @Override
    public String getValue() {
        return LoggingContext.get(CORRELATION_ID);
    }

    @Override
    public void setValue(String value) {
        LoggingContext.put(CORRELATION_ID, value);
    }

    @Override
    public void setValue() {
        LoggingContext.remove(CORRELATION_ID);
    }
}
