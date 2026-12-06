package com.diadsimulation.observability.configuration;

import com.diadsimulation.observability.filter.CorrelationIdFilter;
import com.diadsimulation.observability.properties.ObservabilityProperties;
import com.diadsimulation.observability.tracing.CorrelationIdGenerator;
import jakarta.servlet.Filter;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@AutoConfiguration
@EnableConfigurationProperties(ObservabilityProperties.class)
@ConditionalOnProperty(
        prefix = "diad.observability",
        name = "enabled",
        havingValue = "true",
        matchIfMissing = true
)
public class ObservabilityAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    @ConditionalOnProperty(
            prefix = "diad.observability.correlation",
            name = "enabled",
            havingValue = "true",
            matchIfMissing = true
    )
    public CorrelationIdGenerator correlationIdGenerator() {
        return new CorrelationIdGenerator();
    }

    @Configuration(proxyBeanMethods = false)
    @ConditionalOnClass(Filter.class)
    @ConditionalOnWebApplication(
            type = ConditionalOnWebApplication.Type.SERVLET
    )
    @ConditionalOnProperty(
            prefix = "diad.observability.correlation",
            name = "enabled",
            havingValue = "true",
            matchIfMissing = true
    )
    static class ServletConfiguration {

        @Bean
        @ConditionalOnMissingBean
        public CorrelationIdFilter correlationIdFilter(
                CorrelationIdGenerator generator,
                ObservabilityProperties properties
        ) {
            return new CorrelationIdFilter(
                    generator,
                    properties.correlation().headerName()
            );
        }
    }
}
