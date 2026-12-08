package com.diadsimulation.observability.logging;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.slf4j.LoggerFactory;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.context.annotation.Configuration;

import static com.diadsimulation.observability.constants.SensitiveDataConstants.MASKED_VALUE;
import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(OutputCaptureExtension.class)
class SensitiveDataLoggingIntegrationTest {

    private static final String PASSWORD_FIELD = "password";
    private static final String TOKEN_FIELD = "accessToken";
    private static final String USERNAME_FIELD = "username";
    private static final String PASSWORD_VALUE = "sensitive-password-123";
    private static final String TOKEN_VALUE = "sensitive-token-456";
    private static final String USERNAME_VALUE = "candidate";
    private static final String CPF_VALUE = "123.456.789-00";
    private static final String LOG_MESSAGE = "Sensitive data logging test";

    private static final String STRUCTURED_ENABLED =
            "diad.observability.logging.structured=true";

    private static final String MASKING_DISABLED =
            "diad.observability.masking.enabled=false";

    @AfterEach
    void tearDown() {
        LoggingContext.clear();
    }

    @Test
    void shouldMaskSensitiveFieldsInStructuredLogs(CapturedOutput output) {
        try (var context = application()
                .properties(STRUCTURED_ENABLED)
                .run()) {

            populateLoggingContext();

            LoggerFactory.getLogger(getClass()).info(LOG_MESSAGE);

            assertThat(output.getOut())
                    .contains(jsonField(PASSWORD_FIELD, MASKED_VALUE))
                    .contains(jsonField(TOKEN_FIELD, MASKED_VALUE))
                    .contains(jsonField(USERNAME_FIELD, USERNAME_VALUE))
                    .doesNotContain(PASSWORD_VALUE)
                    .doesNotContain(TOKEN_VALUE);
        }
    }

    @Test
    void shouldPreserveOriginalValuesWhenMaskingIsDisabled(
            CapturedOutput output
    ) {
        try (var context = application()
                .properties(STRUCTURED_ENABLED, MASKING_DISABLED)
                .run()) {

            populateLoggingContext();

            LoggerFactory.getLogger(getClass()).info(LOG_MESSAGE);

            assertThat(output.getOut())
                    .contains(jsonField(PASSWORD_FIELD, PASSWORD_VALUE))
                    .contains(jsonField(TOKEN_FIELD, TOKEN_VALUE))
                    .contains(jsonField(USERNAME_FIELD, USERNAME_VALUE));
        }
    }

    @Test
    void shouldMaskSensitiveDataInStructuredLogMessages(
            CapturedOutput output
    ) {
        try (var context = application()
                .properties(STRUCTURED_ENABLED)
                .run()) {

            logSensitiveMessage();

            assertMaskedMessage(output);
        }
    }

    @Test
    void shouldMaskSensitiveDataInTextLogMessages(CapturedOutput output) {
        try (var context = application().run()) {

            logSensitiveMessage();

            assertMaskedMessage(output);
        }
    }

    @Test
    void shouldPreserveStructuredLogMessagesWhenMaskingIsDisabled(
            CapturedOutput output
    ) {
        try (var context = application()
                .properties(STRUCTURED_ENABLED, MASKING_DISABLED)
                .run()) {

            logSensitiveMessage();

            assertOriginalMessage(output);
        }
    }

    @Test
    void shouldPreserveTextLogMessagesWhenMaskingIsDisabled(
            CapturedOutput output
    ) {
        try (var context = application()
                .properties(MASKING_DISABLED)
                .run()) {

            logSensitiveMessage();

            assertOriginalMessage(output);
        }
    }

    @Test
    void shouldPreserveNonSensitiveStructuredLogMessages(
            CapturedOutput output
    ) {
        try (var context = application()
                .properties(STRUCTURED_ENABLED)
                .run()) {

            LoggerFactory.getLogger(getClass()).info(LOG_MESSAGE);

            assertThat(output.getOut())
                    .contains(jsonField("message", LOG_MESSAGE));
        }
    }

    @Test
    void shouldPreserveNonSensitiveTextLogMessages(CapturedOutput output) {
        try (var context = application().run()) {

            LoggerFactory.getLogger(getClass()).info(LOG_MESSAGE);

            assertThat(output.getOut())
                    .contains(LOG_MESSAGE)
                    .doesNotContain(jsonField("message", LOG_MESSAGE));
        }
    }

    private SpringApplicationBuilder application() {
        return new SpringApplicationBuilder(TestConfiguration.class)
                .web(WebApplicationType.NONE);
    }

    private void assertMaskedMessage(CapturedOutput output) {
        assertThat(output.getOut())
                .contains("CPF: " + MASKED_VALUE)
                .contains("password=" + MASKED_VALUE)
                .contains("Bearer " + MASKED_VALUE)
                .doesNotContain(CPF_VALUE)
                .doesNotContain(PASSWORD_VALUE)
                .doesNotContain(TOKEN_VALUE);
    }

    private void assertOriginalMessage(CapturedOutput output) {
        assertThat(output.getOut())
                .contains("CPF: " + CPF_VALUE)
                .contains("password=" + PASSWORD_VALUE)
                .contains("Bearer " + TOKEN_VALUE);
    }

    private void logSensitiveMessage() {
        LoggerFactory.getLogger(getClass()).info(
                "CPF: {} password={} Bearer {}",
                CPF_VALUE,
                PASSWORD_VALUE,
                TOKEN_VALUE
        );
    }

    private void populateLoggingContext() {
        LoggingContext.put(PASSWORD_FIELD, PASSWORD_VALUE);
        LoggingContext.put(TOKEN_FIELD, TOKEN_VALUE);
        LoggingContext.put(USERNAME_FIELD, USERNAME_VALUE);
    }

    private String jsonField(String field, String value) {
        return "\"" + field + "\":\"" + value + "\"";
    }

    @Configuration(proxyBeanMethods = false)
    static class TestConfiguration {
    }
}
