package com.diadsimulation.observability.configuration;

import com.diadsimulation.observability.properties.ObservabilityProperties;
import com.diadsimulation.observability.tracing.CorrelationIdFeignInterceptor;
import feign.RequestInterceptor;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;

@AutoConfiguration(after = ObservabilityAutoConfiguration.class)
@ConditionalOnClass(RequestInterceptor.class)
@ConditionalOnProperty(
        prefix = "diad.observability",
        name = {"enabled", "correlation.enabled"},
        havingValue = "true",
        matchIfMissing = true
)
public class CorrelationIdFeignConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public CorrelationIdFeignInterceptor correlationIdFeignInterceptor(
            ObservabilityProperties properties
    ) {
        return new CorrelationIdFeignInterceptor(
                properties.correlation().headerName()
        );
    }
}
