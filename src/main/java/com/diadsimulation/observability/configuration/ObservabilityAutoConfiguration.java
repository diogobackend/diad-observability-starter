package com.diadsimulation.observability.configuration;

import com.diadsimulation.observability.properties.ObservabilityProperties;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@AutoConfiguration
@EnableConfigurationProperties(ObservabilityProperties.class)
@ConditionalOnProperty(
        prefix = "diad.observability",
        name = "enabled",
        havingValue = "true",
        matchIfMissing = true
)
public class ObservabilityAutoConfiguration {
}
