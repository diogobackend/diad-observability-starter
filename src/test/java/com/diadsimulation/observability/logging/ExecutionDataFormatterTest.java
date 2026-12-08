package com.diadsimulation.observability.logging;

import org.junit.jupiter.api.Test;
import javax.crypto.spec.SecretKeySpec;
import static org.assertj.core.api.Assertions.assertThat;

class ExecutionDataFormatterTest {

    private final ExecutionDataFormatter formatter =
            new ExecutionDataFormatter();

    @Test
    void shouldFormatNullValue() {
        assertThat(formatter.format("value", null))
                .isEqualTo("null");
    }

    @Test
    void shouldFormatStringValue() {
        assertThat(formatter.format("email", "joao@email.com"))
                .isEqualTo("\"joao@email.com\"");
    }

    @Test
    void shouldFormatNumericValue() {
        assertThat(formatter.format("amount", 100))
                .isEqualTo("100");
    }

    @Test
    void shouldFormatBooleanValue() {
        assertThat(formatter.format("active", true))
                .isEqualTo("true");
    }

    @Test
    void shouldFormatEnumValue() {
        assertThat(formatter.format("status", Status.ACTIVE))
                .isEqualTo("ACTIVE");
    }

    @Test
    void shouldMaskSensitiveParameter() {
        assertThat(formatter.format("password", "123456"))
                .isEqualTo("[REDACTED]");
    }

    @Test
    void shouldFormatLoginRequest() {
        var request = new LoginRequest(
                "joao@email.com",
                null,
                "123456"
        );

        assertThat(formatter.format("request", request))
                .contains("LoginRequest {")
                .contains("email: \"joao@email.com\"")
                .contains("login: null")
                .contains("password: [REDACTED]")
                .doesNotContain("123456");
    }

    @Test
    void shouldMaskAuthenticationTokens() {
        var tokens = new AuthenticationTokens(
                "access-token-value",
                "refresh-token-value"
        );

        assertThat(formatter.format("result", tokens))
                .contains("AuthenticationTokens {")
                .contains("accessToken: [REDACTED]")
                .contains("refreshToken: [REDACTED]")
                .doesNotContain("access-token-value")
                .doesNotContain("refresh-token-value");
    }

    @Test
    void shouldMaskBearerToken() {
        assertThat(formatter.format("value", "Bearer abc123"))
                .contains("[REDACTED]")
                .doesNotContain("abc123");
    }

    @Test
    void shouldEscapeLineBreaks() {
        assertThat(formatter.format("value", "first\r\nsecond"))
                .isEqualTo("\"first\\r\\nsecond\"");
    }

    @Test
    void shouldEscapeDoubleQuotes() {
        assertThat(formatter.format("value", "hello \"world\""))
                .isEqualTo("\"hello \\\"world\\\"\"");
    }

    @Test
    void shouldEscapeBackslashes() {
        assertThat(formatter.format("value", "folder\\file"))
                .isEqualTo("\"folder\\\\file\"");
    }

    @Test
    void shouldOmitArrays() {
        assertThat(formatter.format("values", new String[]{"value"}))
                .isEqualTo("[OMITTED]");

        assertThat(formatter.format("values", new int[]{1, 2}))
                .isEqualTo("[OMITTED]");

        assertThat(formatter.format("values", new LoginRequest[0]))
                .isEqualTo("[OMITTED]");
    }

    @Test
    void shouldOmitUnsupportedJavaObjects() {
        assertThat(formatter.format("value", new Object()))
                .isEqualTo("[OMITTED]");
    }

    @Test
    void shouldOmitNestedObjects() {
        var wrapper = new RequestWrapper(
                new LoginRequest("joao@email.com", null, "123456")
        );

        assertThat(formatter.format("request", wrapper))
                .contains("request: [OMITTED]")
                .doesNotContain("123456");
    }

    @Test
    void shouldIgnoreStaticFields() {
        assertThat(formatter.format("request", new StaticFieldRequest()))
                .contains("name: \"Diogo\"")
                .doesNotContain("CONSTANT");
    }

    @Test
    void shouldIgnoreSyntheticFields() {
        var request = new Runnable() {

            private final ExecutionDataFormatter reference = formatter;

            @Override
            public void run() {
            }
        };

        assertThat(formatter.format("request", request))
                .contains("reference: [OMITTED]")
                .doesNotContain("this$0");
    }

    @Test
    void shouldFormatPrimitiveFields() {
        var request = new PrimitiveRequest(100, true, Status.ACTIVE);

        assertThat(formatter.format("request", request))
                .contains("amount: 100")
                .contains("active: true")
                .contains("status: ACTIVE");
    }

    @Test
    void shouldHandleFieldFormattingException() {
        var request = new FailingRequest();

        assertThat(formatter.format("request", request))
                .contains("status: [OMITTED]");
    }

    @Test
    void shouldSkipInaccessibleFields() {
        var secretKey = new SecretKeySpec(new byte[]{1, 2, 3, 4}, "AES");

        assertThat(formatter.format("value", secretKey))
                .isEqualTo("SecretKeySpec {}");
    }

    private enum Status {
        ACTIVE
    }

    private record LoginRequest(
            String email,
            String login,
            String password
    ) {
    }

    private record AuthenticationTokens(
            String accessToken,
            String refreshToken
    ) {
    }

    private record RequestWrapper(LoginRequest request) {
    }

    private record PrimitiveRequest(
            int amount,
            boolean active,
            Status status
    ) {
    }

    private static class StaticFieldRequest {

        private static final String CONSTANT = "constant";

        private final String name = "Diogo";
    }

    private static class FailingRequest {

        private final FailingStatus status = FailingStatus.ACTIVE;
    }

    private enum FailingStatus {
        ACTIVE;

        @Override
        public String toString() {
            throw new IllegalStateException("Formatting error");
        }
    }
}
