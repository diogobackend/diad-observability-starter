package com.diadsimulation.observability.configuration;

import com.diadsimulation.observability.filter.CorrelationIdWebFilter;
import com.diadsimulation.observability.properties.ObservabilityProperties;
import com.diadsimulation.observability.tracing.CorrelationIdGenerator;
import com.diadsimulation.observability.tracing.CorrelationIdWebClientFilter;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.webclient.WebClientCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.server.WebFilter;

@AutoConfiguration(after = ObservabilityAutoConfiguration.class)
@ConditionalOnProperty(
        prefix = "diad.observability",
        name = {"enabled", "correlation.enabled"},
        havingValue = "true",
        matchIfMissing = true
)
public class CorrelationIdReactiveConfiguration {

    @Configuration(proxyBeanMethods = false)
    @ConditionalOnClass(WebFilter.class)
    @ConditionalOnWebApplication(
            type = ConditionalOnWebApplication.Type.REACTIVE
    )
    static class ReactiveServerConfiguration {

        private static final int CORRELATION_FILTER_ORDER =
                Ordered.HIGHEST_PRECEDENCE + 10;

        @Bean
        @ConditionalOnMissingBean
        @Order(CORRELATION_FILTER_ORDER)
        public CorrelationIdWebFilter correlationIdWebFilter(
                CorrelationIdGenerator generator,
                ObservabilityProperties properties
        ) {
            return new CorrelationIdWebFilter(
                    generator,
                    properties.correlation().headerName()
            );
        }
    }

    @Configuration(proxyBeanMethods = false)
    @ConditionalOnClass({WebClient.class, WebClientCustomizer.class})
    static class ReactiveClientConfiguration {

        @Bean
        @ConditionalOnMissingBean
        public CorrelationIdWebClientFilter correlationIdWebClientFilter(
                ObservabilityProperties properties
        ) {
            return new CorrelationIdWebClientFilter(
                    properties.correlation().headerName()
            );
        }

        @Bean
        public WebClientCustomizer correlationIdWebClientCustomizer(
                CorrelationIdWebClientFilter filter
        ) {
            return builder -> builder.filter(filter);
        }
    }
}
