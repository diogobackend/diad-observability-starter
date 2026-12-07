package com.diadsimulation.observability.masking;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.stream.Stream;

import static com.diadsimulation.observability.constants.SensitiveDataConstants.MASKED_VALUE;
import static com.diadsimulation.observability.constants.SensitiveDataConstants.SENSITIVE_FIELDS;
import static org.assertj.core.api.Assertions.assertThat;

class SensitiveDataMaskerTest {

    private static final String SENSITIVE_FIELD = "password";
    private static final String NON_SENSITIVE_FIELD = "username";
    private static final String ORIGINAL_VALUE = "original-value";
    private static final String EMPTY_VALUE = "";

    private final SensitiveDataMasker masker = new SensitiveDataMasker();

    @Test
    void shouldRecognizeAllConfiguredSensitiveFields() {
        assertThat(SENSITIVE_FIELDS).allMatch(masker::isSensitive);
    }

    @ParameterizedTest
    @MethodSource("sensitiveFields")
    void shouldRecognizeSensitiveFields(String fieldName) {
        assertThat(masker.isSensitive(fieldName)).isTrue();
    }

    @ParameterizedTest
    @MethodSource("fieldsToMask")
    void shouldMaskSensitiveFields(String fieldName) {
        assertThat(masker.mask(fieldName, ORIGINAL_VALUE))
                .isEqualTo(MASKED_VALUE);
    }

    @ParameterizedTest
    @MethodSource("nonSensitiveFields")
    void shouldPreserveNonSensitiveFields(String fieldName) {
        assertThat(masker.isSensitive(fieldName)).isFalse();

        assertThat(masker.mask(fieldName, ORIGINAL_VALUE))
                .isEqualTo(ORIGINAL_VALUE);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "---", "___"})
    void shouldRejectInvalidFieldNames(String fieldName) {
        assertThat(masker.isSensitive(fieldName)).isFalse();

        assertThat(masker.mask(fieldName, ORIGINAL_VALUE))
                .isEqualTo(ORIGINAL_VALUE);
    }

    @Test
    void shouldPreserveNullSensitiveValue() {
        assertThat(masker.mask(SENSITIVE_FIELD, null)).isNull();
    }

    @Test
    void shouldPreserveNullNonSensitiveValue() {
        assertThat(masker.mask(NON_SENSITIVE_FIELD, null)).isNull();
    }

    @Test
    void shouldMaskEmptySensitiveValue() {
        assertThat(masker.mask(SENSITIVE_FIELD, EMPTY_VALUE))
                .isEqualTo(MASKED_VALUE);
    }

    @Test
    void shouldPreserveEmptyNonSensitiveValue() {
        assertThat(masker.mask(NON_SENSITIVE_FIELD, EMPTY_VALUE))
                .isEmpty();
    }

    private static Stream<String> sensitiveFields() {
        return Stream.of(
                "password",
                "PASSWORD",
                "senha",
                "CPF",
                "rg",
                "authorization",
                "accessToken",
                "access_token",
                "refresh-token",
                "api_key",
                "client-secret",
                "secret",
                "credentials",
                "cookie",
                "Set-Cookie"
        );
    }

    private static Stream<String> fieldsToMask() {
        return Stream.of(
                "password",
                "CPF",
                "accessToken",
                "refresh_token",
                "Authorization",
                "api-key"
        );
    }

    private static Stream<String> nonSensitiveFields() {
        return Stream.of(
                "username",
                "status",
                "durationMs",
                "correlationId",
                "traceId",
                "spanId"
        );
    }
}
