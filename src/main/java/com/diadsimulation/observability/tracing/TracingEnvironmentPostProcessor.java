package com.diadsimulation.observability.tracing;

import org.springframework.boot.EnvironmentPostProcessor;
import org.springframework.boot.SpringApplication;
import org.springframework.core.Ordered;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;

import java.util.HashMap;
import java.util.Map;

public final class TracingEnvironmentPostProcessor implements EnvironmentPostProcessor, Ordered {

    private static final String PROPERTY_SOURCE_NAME = "diadTracingDefaults";

    private static final String OBSERVABILITY_ENABLED = "diad.observability.enabled";
    private static final String TRACING_ENABLED = "diad.observability.tracing.enabled";

    private static final String EXPORT_ENABLED = "management.tracing.export.enabled";
    private static final String SAMPLING_PROBABILITY = "management.tracing.sampling.probability";
    private static final String PROPAGATION_TYPE = "management.tracing.propagation.type";

    private static final double DEFAULT_SAMPLING_PROBABILITY = 0.1;
    private static final String DEFAULT_PROPAGATION_TYPE = "W3C";

    @Override
    public void postProcessEnvironment(
            ConfigurableEnvironment environment,
            SpringApplication application
    ) {
        Map<String, Object> properties = new HashMap<>();

        if (isTracingEnabled(environment)) {
            properties.put(EXPORT_ENABLED, true);
            properties.put(SAMPLING_PROBABILITY, DEFAULT_SAMPLING_PROBABILITY);
            properties.put(PROPAGATION_TYPE, DEFAULT_PROPAGATION_TYPE);
        } else {
            properties.put(EXPORT_ENABLED, false);
        }

        environment.getPropertySources()
                .addLast(new MapPropertySource(PROPERTY_SOURCE_NAME, properties));
    }

    private boolean isTracingEnabled(ConfigurableEnvironment environment) {
        return environment.getProperty(OBSERVABILITY_ENABLED, Boolean.class, true)
                && environment.getProperty(TRACING_ENABLED, Boolean.class, true);
    }

    @Override
    public int getOrder() {
        return Ordered.LOWEST_PRECEDENCE;
    }
}
