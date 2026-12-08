package com.diadsimulation.observability.logging;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.slf4j.LoggerFactory;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.context.annotation.Configuration;

import static com.diadsimulation.observability.constants.LoggingConstants.CORRELATION_ID;
import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(OutputCaptureExtension.class)
class StructuredLoggingIntegrationTest {

    private static final String CONSOLE_FORMAT = "logging.structured.format.console";
    private static final String LOGSTASH_FORMAT = "logstash";
    private static final String CORRELATION_VALUE = "correlation-integration-123";
    private static final String LOG_MESSAGE = "Structured logging integration test";
    private static final String APPLICATION_NAME = "observability-integration-test";

    private static final String STRUCTURED_ENABLED =
            "diad.observability.logging.structured=true";

    @Test
    void shouldGenerateStructuredLogsWithCorrelationId(CapturedOutput output) {
        try (var context = new SpringApplicationBuilder(TestConfiguration.class)
                .web(WebApplicationType.NONE)
                .properties(
                        "spring.application.name=" + APPLICATION_NAME,
                        STRUCTURED_ENABLED
                )
                .run()) {

            assertThat(context.getEnvironment().getProperty(CONSOLE_FORMAT))
                    .isEqualTo(LOGSTASH_FORMAT);

            LoggingContext.put(CORRELATION_ID, CORRELATION_VALUE);

            LoggerFactory.getLogger(getClass()).info(LOG_MESSAGE);

            assertThat(output.getOut())
                    .contains("\"message\":\"" + LOG_MESSAGE + "\"")
                    .contains("\"" + CORRELATION_ID + "\":\"" + CORRELATION_VALUE + "\"");

        } finally {
            LoggingContext.clear();
        }
    }

    @Configuration(proxyBeanMethods = false)
    static class TestConfiguration {
    }
}
