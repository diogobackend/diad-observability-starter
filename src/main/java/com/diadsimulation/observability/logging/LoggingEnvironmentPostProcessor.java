package com.diadsimulation.observability.logging;

import org.springframework.boot.EnvironmentPostProcessor;
import org.springframework.boot.SpringApplication;
import org.springframework.core.Ordered;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;

import java.util.Map;

public class LoggingEnvironmentPostProcessor implements EnvironmentPostProcessor, Ordered {

    private static final String PROPERTY_SOURCE_NAME = "diadObservabilityLogging";
    private static final String OBSERVABILITY_ENABLED = "diad.observability.enabled";
    private static final String LOGGING_ENABLED = "diad.observability.logging.enabled";
    private static final String STRUCTURED_ENABLED = "diad.observability.logging.structured";
    private static final String CONSOLE_FORMAT = "logging.structured.format.console";
    private static final String LOGSTASH_FORMAT = "logstash";

    @Override
    public void postProcessEnvironment(
            ConfigurableEnvironment environment,
            SpringApplication application
    ) {
        if (!isEnabled(environment)) {
            return;
        }

        var properties = Map.<String, Object>of(
                CONSOLE_FORMAT, LOGSTASH_FORMAT
        );

        environment.getPropertySources().addLast(
                new MapPropertySource(PROPERTY_SOURCE_NAME, properties)
        );
    }

    private boolean isEnabled(ConfigurableEnvironment environment) {
        return environment.getProperty(OBSERVABILITY_ENABLED, Boolean.class, true)
                && environment.getProperty(LOGGING_ENABLED, Boolean.class, true)
                && environment.getProperty(STRUCTURED_ENABLED, Boolean.class, true);
    }

    @Override
    public int getOrder() {
        return Ordered.LOWEST_PRECEDENCE;
    }
}
