package com.diadsimulation.observability.logging;

import org.junit.jupiter.api.Test;
import org.springframework.boot.SpringApplication;
import org.springframework.core.Ordered;
import org.springframework.mock.env.MockEnvironment;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

class LoggingEnvironmentPostProcessorTest {

    private static final String CONSOLE_FORMAT = "logging.structured.format.console";
    private static final String CONSOLE_PATTERN = "logging.pattern.console";
    private static final String LOGGING_CONFIG = "logging.config";
    private static final String LOGBACK_CONFIG = "classpath:diad-logback.xml";
    private static final String MESSAGE_PATTERN = "%msg%n";
    private static final String LOGSTASH_FORMAT = "logstash";
    private static final String ECS_FORMAT = "ecs";
    private static final String OBSERVABILITY_ENABLED = "diad.observability.enabled";
    private static final String LOGGING_ENABLED = "diad.observability.logging.enabled";
    private static final String STRUCTURED_ENABLED = "diad.observability.logging.structured";
    private static final String CORRELATION_ENABLED = "diad.observability.correlation.enabled";
    private static final String MASKING_ENABLED = "diad.observability.masking.enabled";
    private static final String CONTEXT_PROPAGATION = "spring.reactor.context-propagation";
    private static final String AUTO_PROPAGATION = "auto";
    private static final String LIMITED_PROPAGATION = "limited";
    private static final String DISABLED = "false";

    private final LoggingEnvironmentPostProcessor processor =
            new LoggingEnvironmentPostProcessor();

    private final MockEnvironment environment = new MockEnvironment();

    private final SpringApplication application = mock(SpringApplication.class);

    @Test
    void shouldEnableMaskedTextLoggingByDefault() {
        processor.postProcessEnvironment(environment, application);

        assertThat(environment.getProperty(CONSOLE_FORMAT)).isNull();
        assertThat(environment.getProperty(CONSOLE_PATTERN)).isNull();

        assertThat(environment.getProperty(LOGGING_CONFIG))
                .isEqualTo(LOGBACK_CONFIG);
    }

    @Test
    void shouldEnableStructuredLoggingWhenExplicitlyEnabled() {
        environment.setProperty(STRUCTURED_ENABLED, "true");

        processor.postProcessEnvironment(environment, application);

        assertThat(environment.getProperty(CONSOLE_FORMAT))
                .isEqualTo(LOGSTASH_FORMAT);

        assertThat(environment.getProperty(LOGGING_CONFIG)).isNull();
        assertThat(environment.getProperty(CONSOLE_PATTERN)).isNull();
    }

    @Test
    void shouldEnableSimpleLoggingWhenMaskingIsDisabled() {
        environment.setProperty(MASKING_ENABLED, DISABLED);

        processor.postProcessEnvironment(environment, application);

        assertThat(environment.getProperty(CONSOLE_PATTERN))
                .isEqualTo(MESSAGE_PATTERN);

        assertThat(environment.getProperty(LOGGING_CONFIG)).isNull();
        assertThat(environment.getProperty(CONSOLE_FORMAT)).isNull();
    }

    @Test
    void shouldEnableContextPropagationByDefault() {
        processor.postProcessEnvironment(environment, application);

        assertThat(environment.getProperty(CONTEXT_PROPAGATION))
                .isEqualTo(AUTO_PROPAGATION);
    }

    @Test
    void shouldNotConfigureObservabilityWhenDisabled() {
        environment.setProperty(OBSERVABILITY_ENABLED, DISABLED);

        processor.postProcessEnvironment(environment, application);

        assertThat(environment.getProperty(CONSOLE_FORMAT)).isNull();
        assertThat(environment.getProperty(CONSOLE_PATTERN)).isNull();
        assertThat(environment.getProperty(LOGGING_CONFIG)).isNull();
        assertThat(environment.getProperty(CONTEXT_PROPAGATION)).isNull();
    }

    @Test
    void shouldNotConfigureLoggingWhenLoggingIsDisabled() {
        environment.setProperty(LOGGING_ENABLED, DISABLED);

        processor.postProcessEnvironment(environment, application);

        assertThat(environment.getProperty(CONSOLE_FORMAT)).isNull();
        assertThat(environment.getProperty(CONSOLE_PATTERN)).isNull();
        assertThat(environment.getProperty(LOGGING_CONFIG)).isNull();

        assertThat(environment.getProperty(CONTEXT_PROPAGATION))
                .isEqualTo(AUTO_PROPAGATION);
    }

    @Test
    void shouldEnableMaskedLoggingWhenStructuredLoggingIsDisabled() {
        environment.setProperty(STRUCTURED_ENABLED, DISABLED);

        processor.postProcessEnvironment(environment, application);

        assertThat(environment.getProperty(CONSOLE_FORMAT)).isNull();

        assertThat(environment.getProperty(LOGGING_CONFIG))
                .isEqualTo(LOGBACK_CONFIG);

        assertThat(environment.getProperty(CONTEXT_PROPAGATION))
                .isEqualTo(AUTO_PROPAGATION);
    }

    @Test
    void shouldNotConfigurePropagationWhenCorrelationIsDisabled() {
        environment.setProperty(CORRELATION_ENABLED, DISABLED);

        processor.postProcessEnvironment(environment, application);

        assertThat(environment.getProperty(CONTEXT_PROPAGATION)).isNull();

        assertThat(environment.getProperty(LOGGING_CONFIG))
                .isEqualTo(LOGBACK_CONFIG);
    }

    @Test
    void shouldPreserveExistingLoggingFormat() {
        environment.setProperty(STRUCTURED_ENABLED, "true");
        environment.setProperty(CONSOLE_FORMAT, ECS_FORMAT);

        processor.postProcessEnvironment(environment, application);

        assertThat(environment.getProperty(CONSOLE_FORMAT))
                .isEqualTo(ECS_FORMAT);
    }

    @Test
    void shouldPreserveExistingLoggingConfiguration() {
        environment.setProperty(
                LOGGING_CONFIG,
                "classpath:custom-logback.xml"
        );

        processor.postProcessEnvironment(environment, application);

        assertThat(environment.getProperty(LOGGING_CONFIG))
                .isEqualTo("classpath:custom-logback.xml");
    }

    @Test
    void shouldPreserveExistingConsolePattern() {
        environment.setProperty(MASKING_ENABLED, DISABLED);
        environment.setProperty(CONSOLE_PATTERN, "%level %msg%n");

        processor.postProcessEnvironment(environment, application);

        assertThat(environment.getProperty(CONSOLE_PATTERN))
                .isEqualTo("%level %msg%n");
    }

    @Test
    void shouldPreserveExistingContextPropagation() {
        environment.setProperty(CONTEXT_PROPAGATION, LIMITED_PROPAGATION);

        processor.postProcessEnvironment(environment, application);

        assertThat(environment.getProperty(CONTEXT_PROPAGATION))
                .isEqualTo(LIMITED_PROPAGATION);
    }

    @Test
    void shouldNotAddPropertySourceWhenAllFeaturesAreDisabled() {
        environment.setProperty(LOGGING_ENABLED, DISABLED);
        environment.setProperty(CORRELATION_ENABLED, DISABLED);

        processor.postProcessEnvironment(environment, application);

        assertThat(environment.getProperty(CONSOLE_FORMAT)).isNull();
        assertThat(environment.getProperty(CONSOLE_PATTERN)).isNull();
        assertThat(environment.getProperty(LOGGING_CONFIG)).isNull();
        assertThat(environment.getProperty(CONTEXT_PROPAGATION)).isNull();

        assertThat(environment.getPropertySources().contains("diadObservabilityLogging"))
                .isFalse();
    }

    @Test
    void shouldHaveLowestPrecedence() {
        assertThat(processor.getOrder())
                .isEqualTo(Ordered.LOWEST_PRECEDENCE);
    }
}
