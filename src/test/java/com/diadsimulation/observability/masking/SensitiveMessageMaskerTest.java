package com.diadsimulation.observability.masking;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;

import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

class SensitiveMessageMaskerTest {

    private final SensitiveMessageMasker masker = new SensitiveMessageMasker();

    @ParameterizedTest
    @MethodSource("bearerMessages")
    void shouldMaskBearerTokens(String message) {
        assertThat(masker.mask(message))
                .endsWith(" [REDACTED]")
                .doesNotContain("abc123");
    }

    @ParameterizedTest
    @MethodSource("cpfMessages")
    void shouldMaskCpf(String message) {
        assertThat(masker.mask(message))
                .isEqualTo("CPF: [REDACTED]");
    }

    @ParameterizedTest
    @MethodSource("passwordMessages")
    void shouldMaskPasswords(String message) {
        assertThat(masker.mask(message))
                .endsWith("[REDACTED]")
                .doesNotContain("abc123");
    }

    @ParameterizedTest
    @MethodSource("safeMessages")
    void shouldPreserveNonSensitiveMessages(String message) {
        assertThat(masker.mask(message)).isEqualTo(message);
    }

    @ParameterizedTest
    @NullAndEmptySource
    void shouldPreserveNullAndEmptyMessages(String message) {
        assertThat(masker.mask(message)).isEqualTo(message);
    }

    @Test
    void shouldPreserveBlankMessage() {
        assertThat(masker.mask("   ")).isEqualTo("   ");
    }

    @Test
    void shouldMaskMultipleSensitiveValues() {
        var message = "CPF: 123.456.789-00 password=abc123 Bearer token456";
        var expected = "CPF: [REDACTED] password=[REDACTED] Bearer [REDACTED]";

        assertThat(masker.mask(message)).isEqualTo(expected);
    }

    @Test
    void shouldPreserveAlreadyMaskedMessage() {
        var message = "password=[REDACTED]";

        assertThat(masker.mask(message)).isEqualTo(message);
    }

    @Test
    void shouldPreserveClosingBraceAfterMaskedPassword() {
        var message = "Params: {password: [REDACTED]}";

        assertThat(masker.mask(message)).isEqualTo(message);
    }

    @Test
    void shouldPreserveSuccessfulExecutionMessage() {
        var message = "Params: {email: null, login: \"diogodev7\", "
                + "password: [REDACTED]} | Result: AuthenticationTokens "
                + "{accessToken: [REDACTED], refreshToken: [REDACTED]}";

        assertThat(masker.mask(message)).isEqualTo(message);
    }

    @Test
    void shouldPreserveFailedExecutionMessage() {
        var message = "Params: {email: null, login: \"diogodev7\", "
                + "password: [REDACTED]} | Exception: BadCredentialsException";

        assertThat(masker.mask(message)).isEqualTo(message);
    }

    private static Stream<String> bearerMessages() {
        return Stream.of(
                "Bearer abc123",
                "bearer abc123",
                "BEARER abc123",
                "Authorization: Bearer abc123",
                "Bearer abc123.header.signature"
        );
    }

    private static Stream<String> cpfMessages() {
        return Stream.of(
                "CPF: 123.456.789-00",
                "CPF: 12345678900"
        );
    }

    private static Stream<String> passwordMessages() {
        return Stream.of(
                "password=abc123",
                "PASSWORD=abc123",
                "password: abc123",
                "senha=abc123",
                "senha: abc123",
                "password=\"abc123\"",
                "password='abc123'",
                "password=\"abc123 with spaces\""
        );
    }

    private static Stream<String> safeMessages() {
        return Stream.of(
                "User authenticated successfully",
                "Request completed with status 200",
                "Application started",
                "Duration: 150ms",
                "Correlation ID: correlation-123"
        );
    }
}
