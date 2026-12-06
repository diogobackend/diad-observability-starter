package com.diadsimulation.observability.tracing;

import java.util.UUID;
import java.util.regex.Pattern;

public final class CorrelationIdGenerator {

    private static final Pattern VALID_PATTERN =
            Pattern.compile("[a-zA-Z0-9_-]{1,128}");

    public String generate() {
        return UUID.randomUUID().toString();
    }

    public String resolve(String correlationId) {
        return isValid(correlationId) ? correlationId : generate();
    }

    public boolean isValid(String correlationId) {
        return correlationId != null
                && VALID_PATTERN.matcher(correlationId).matches();
    }
}
