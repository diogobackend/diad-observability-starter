package com.diadsimulation.observability.configuration;

import com.diadsimulation.observability.properties.ObservabilityProperties;
import com.diadsimulation.observability.tracing.CorrelationIdInterceptor;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.restclient.RestClientCustomizer;
import org.springframework.boot.restclient.RestTemplateCustomizer;
import org.springframework.context.annotation.Bean;

@AutoConfiguration(after = ObservabilityAutoConfiguration.class)
@ConditionalOnClass({RestClientCustomizer.class, RestTemplateCustomizer.class})
@ConditionalOnProperty(
        prefix = "diad.observability",
        name = {"enabled", "correlation.enabled"},
        havingValue = "true",
        matchIfMissing = true
)
public class CorrelationIdClientConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public CorrelationIdInterceptor correlationIdInterceptor(
            ObservabilityProperties properties
    ) {
        return new CorrelationIdInterceptor(
                properties.correlation().headerName()
        );
    }

    @Bean
    public RestClientCustomizer correlationIdRestClientCustomizer(
            CorrelationIdInterceptor interceptor
    ) {
        return builder -> builder.requestInterceptor(interceptor);
    }

    @Bean
    public RestTemplateCustomizer correlationIdRestTemplateCustomizer(
            CorrelationIdInterceptor interceptor
    ) {
        return restTemplate -> restTemplate.getInterceptors().add(interceptor);
    }
}
