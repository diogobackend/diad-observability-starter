package com.diadsimulation.observability.logging;

import org.springframework.boot.EnvironmentPostProcessor;
import org.springframework.boot.SpringApplication;
import org.springframework.core.Ordered;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;

import java.util.HashMap;

public class LoggingEnvironmentPostProcessor implements EnvironmentPostProcessor, Ordered {

    private static final String PROPERTY_SOURCE_NAME = "diadObservabilityLogging";
    private static final String OBSERVABILITY_ENABLED = "diad.observability.enabled";
    private static final String LOGGING_ENABLED = "diad.observability.logging.enabled";
    private static final String STRUCTURED_ENABLED = "diad.observability.logging.structured";
    private static final String CORRELATION_ENABLED = "diad.observability.correlation.enabled";
    private static final String MASKING_ENABLED = "diad.observability.masking.enabled";
    private static final String CONSOLE_FORMAT = "logging.structured.format.console";
    private static final String CONSOLE_PATTERN = "logging.pattern.console";
    private static final String LOGGING_CONFIG = "logging.config";
    private static final String LOGBACK_CONFIG = "classpath:diad-logback.xml";
    private static final String LOGSTASH_FORMAT = "logstash";
    private static final String MESSAGE_PATTERN = "%msg%n";
    private static final String CONTEXT_PROPAGATION = "spring.reactor.context-propagation";
    private static final String AUTO_PROPAGATION = "auto";

    @Override
    public void postProcessEnvironment(
            ConfigurableEnvironment environment,
            SpringApplication application
    ) {
        if (!isEnabled(environment, OBSERVABILITY_ENABLED)) {
            return;
        }

        var properties = new HashMap<String, Object>();

        if (isEnabled(environment, LOGGING_ENABLED)) {
            if (environment.getProperty(STRUCTURED_ENABLED, Boolean.class, false)) {
                properties.put(CONSOLE_FORMAT, LOGSTASH_FORMAT);
            } else if (isEnabled(environment, MASKING_ENABLED)) {
                properties.put(LOGGING_CONFIG, LOGBACK_CONFIG);
            } else {
                properties.put(CONSOLE_PATTERN, MESSAGE_PATTERN);
            }
        }

        if (isEnabled(environment, CORRELATION_ENABLED)) {
            properties.put(CONTEXT_PROPAGATION, AUTO_PROPAGATION);
        }

        if (!properties.isEmpty()) {
            environment.getPropertySources().addLast(
                    new MapPropertySource(PROPERTY_SOURCE_NAME, properties)
            );
        }
    }

    private boolean isEnabled(
            ConfigurableEnvironment environment,
            String property
    ) {
        return environment.getProperty(property, Boolean.class, true);
    }

    @Override
    public int getOrder() {
        return Ordered.LOWEST_PRECEDENCE;
    }
}

