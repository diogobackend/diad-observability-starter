package com.diadsimulation.observability.logging;

import org.junit.jupiter.api.Test;
import org.springframework.boot.SpringApplication;
import org.springframework.core.Ordered;
import org.springframework.mock.env.MockEnvironment;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

class LoggingEnvironmentPostProcessorTest {

    private static final String CONSOLE_FORMAT = "logging.structured.format.console";
    private static final String LOGSTASH_FORMAT = "logstash";
    private static final String ECS_FORMAT = "ecs";
    private static final String OBSERVABILITY_ENABLED = "diad.observability.enabled";
    private static final String LOGGING_ENABLED = "diad.observability.logging.enabled";
    private static final String STRUCTURED_ENABLED = "diad.observability.logging.structured";
    private static final String CORRELATION_ENABLED = "diad.observability.correlation.enabled";
    private static final String CONTEXT_PROPAGATION = "spring.reactor.context-propagation";
    private static final String AUTO_PROPAGATION = "auto";
    private static final String LIMITED_PROPAGATION = "limited";
    private static final String DISABLED = "false";

    private final LoggingEnvironmentPostProcessor processor =
            new LoggingEnvironmentPostProcessor();

    private final MockEnvironment environment = new MockEnvironment();

    private final SpringApplication application = mock(SpringApplication.class);

    @Test
    void shouldEnableStructuredLoggingByDefault() {
        processor.postProcessEnvironment(environment, application);

        assertThat(environment.getProperty(CONSOLE_FORMAT))
                .isEqualTo(LOGSTASH_FORMAT);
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
        assertThat(environment.getProperty(CONTEXT_PROPAGATION)).isNull();
    }

    @Test
    void shouldNotConfigureLoggingWhenLoggingIsDisabled() {
        environment.setProperty(LOGGING_ENABLED, DISABLED);

        processor.postProcessEnvironment(environment, application);

        assertThat(environment.getProperty(CONSOLE_FORMAT)).isNull();

        assertThat(environment.getProperty(CONTEXT_PROPAGATION))
                .isEqualTo(AUTO_PROPAGATION);
    }

    @Test
    void shouldNotConfigureLoggingWhenStructuredLoggingIsDisabled() {
        environment.setProperty(STRUCTURED_ENABLED, DISABLED);

        processor.postProcessEnvironment(environment, application);

        assertThat(environment.getProperty(CONSOLE_FORMAT)).isNull();

        assertThat(environment.getProperty(CONTEXT_PROPAGATION))
                .isEqualTo(AUTO_PROPAGATION);
    }

    @Test
    void shouldNotConfigurePropagationWhenCorrelationIsDisabled() {
        environment.setProperty(CORRELATION_ENABLED, DISABLED);

        processor.postProcessEnvironment(environment, application);

        assertThat(environment.getProperty(CONTEXT_PROPAGATION)).isNull();

        assertThat(environment.getProperty(CONSOLE_FORMAT))
                .isEqualTo(LOGSTASH_FORMAT);
    }

    @Test
    void shouldPreserveExistingLoggingFormat() {
        environment.setProperty(CONSOLE_FORMAT, ECS_FORMAT);

        processor.postProcessEnvironment(environment, application);

        assertThat(environment.getProperty(CONSOLE_FORMAT))
                .isEqualTo(ECS_FORMAT);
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
