package com.diadsimulation.observability.metrics;

import org.springframework.boot.EnvironmentPostProcessor;
import org.springframework.boot.SpringApplication;
import org.springframework.core.Ordered;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;

import java.util.HashMap;
import java.util.Map;

public final class MetricsEnvironmentPostProcessor implements EnvironmentPostProcessor, Ordered {

    private static final String PROPERTY_SOURCE_NAME = "diadMetricsDefaults";

    private static final String OBSERVABILITY_ENABLED = "diad.observability.enabled";
    private static final String METRICS_ENABLED = "diad.observability.metrics.enabled";

    private static final String DEFAULT_EXPORT_ENABLED = "management.defaults.metrics.export.enabled";
    private static final String PROMETHEUS_ENABLED = "management.prometheus.metrics.export.enabled";
    private static final String APPLICATION_TAG = "management.metrics.tags.application";
    private static final String APPLICATION_NAME = "${spring.application.name:diad-application}";

    private static final String HTTP_PERCENTILES_HISTOGRAM =
            "management.metrics.distribution.percentiles-histogram.http.server.requests";

    @Override
    public void postProcessEnvironment(
            ConfigurableEnvironment environment,
            SpringApplication application
    ) {
        Map<String, Object> properties = new HashMap<>();

        if (isMetricsEnabled(environment)) {
            properties.put(PROMETHEUS_ENABLED, true);
            properties.put(APPLICATION_TAG, APPLICATION_NAME);
            properties.put(HTTP_PERCENTILES_HISTOGRAM, true);
        } else {
            properties.put(DEFAULT_EXPORT_ENABLED, false);
            properties.put(PROMETHEUS_ENABLED, false);
        }

        environment.getPropertySources()
                .addLast(new MapPropertySource(PROPERTY_SOURCE_NAME, properties));
    }

    private boolean isMetricsEnabled(ConfigurableEnvironment environment) {
        return environment.getProperty(OBSERVABILITY_ENABLED, Boolean.class, true)
                && environment.getProperty(METRICS_ENABLED, Boolean.class, true);
    }

    @Override
    public int getOrder() {
        return Ordered.LOWEST_PRECEDENCE;
    }
}
