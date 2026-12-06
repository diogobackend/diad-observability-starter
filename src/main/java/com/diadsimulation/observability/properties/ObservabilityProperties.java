package com.diadsimulation.observability.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

@ConfigurationProperties(prefix = "diad.observability")
public record ObservabilityProperties(
        @DefaultValue("true") boolean enabled,
        @DefaultValue Logging logging,
        @DefaultValue Correlation correlation,
        @DefaultValue Tracing tracing,
        @DefaultValue Metrics metrics,
        @DefaultValue Masking masking
) {

    public record Logging(
            @DefaultValue("true") boolean enabled,
            @DefaultValue("true") boolean structured
    ) {
    }

    public record Correlation(
            @DefaultValue("true") boolean enabled,
            @DefaultValue("X-Correlation-ID") String headerName
    ) {
    }

    public record Tracing(
            @DefaultValue("true") boolean enabled
    ) {
    }

    public record Metrics(
            @DefaultValue("true") boolean enabled
    ) {
    }

    public record Masking(
            @DefaultValue("true") boolean enabled
    ) {
    }
}
