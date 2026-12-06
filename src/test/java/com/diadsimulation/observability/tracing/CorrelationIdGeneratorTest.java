package com.diadsimulation.observability.tracing;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class CorrelationIdGeneratorTest {

    private static final String VALID_CORRELATION_ID = "correlation-123";
    private static final int MAX_LENGTH = 128;

    private final CorrelationIdGenerator generator = new CorrelationIdGenerator();

    @Test
    void shouldGenerateValidUuid() {
        var correlationId = generator.generate();

        assertThat(UUID.fromString(correlationId).toString())
                .isEqualTo(correlationId);
    }

    @Test
    void shouldGenerateUniqueIdentifiers() {
        assertThat(generator.generate())
                .isNotEqualTo(generator.generate());
    }

    @Test
    void shouldPreserveValidCorrelationId() {
        assertThat(generator.resolve(VALID_CORRELATION_ID))
                .isEqualTo(VALID_CORRELATION_ID);
    }

    @ParameterizedTest
    @ValueSource(strings = {"abc", "ABC123", "correlation-123", "request_id"})
    void shouldAcceptValidCorrelationId(String correlationId) {
        assertThat(generator.isValid(correlationId)).isTrue();
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "invalid id", "invalid@id", "invalid\nid"})
    void shouldRejectInvalidCorrelationId(String correlationId) {
        assertThat(generator.isValid(correlationId)).isFalse();
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "invalid id", "invalid@id", "invalid\nid"})
    void shouldGenerateNewIdWhenInvalid(String correlationId) {
        var generatedId = generator.resolve(correlationId);

        assertThat(generator.isValid(generatedId)).isTrue();
        assertThat(generatedId).isNotEqualTo(correlationId);
    }

    @Test
    void shouldAcceptMaximumLength() {
        var correlationId = "a".repeat(MAX_LENGTH);

        assertThat(generator.isValid(correlationId)).isTrue();
    }

    @Test
    void shouldRejectExceededMaximumLength() {
        var correlationId = "a".repeat(MAX_LENGTH + 1);

        assertThat(generator.isValid(correlationId)).isFalse();
    }

    @Test
    void shouldReplaceCorrelationIdWhenLengthIsExceeded() {
        var correlationId = "a".repeat(MAX_LENGTH + 1);
        var generatedId = generator.resolve(correlationId);

        assertThat(generator.isValid(generatedId)).isTrue();
        assertThat(generatedId).isNotEqualTo(correlationId);
    }
}
