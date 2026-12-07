package com.diadsimulation.observability.configuration;

import com.diadsimulation.observability.filter.HttpRequestLoggingWebFilter;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication.Type;
import org.springframework.context.annotation.Bean;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.web.server.WebFilter;

@AutoConfiguration(after = CorrelationIdReactiveConfiguration.class)
@ConditionalOnClass(WebFilter.class)
@ConditionalOnWebApplication(type = Type.REACTIVE)
@ConditionalOnProperty(
        prefix = "diad.observability",
        name = {"enabled", "logging.enabled"},
        havingValue = "true",
        matchIfMissing = true
)
public class HttpRequestLoggingReactiveConfiguration {

    private static final int HTTP_LOGGING_FILTER_ORDER =
            Ordered.LOWEST_PRECEDENCE;

    @Bean
    @ConditionalOnMissingBean
    @Order(HTTP_LOGGING_FILTER_ORDER)
    public HttpRequestLoggingWebFilter httpRequestLoggingWebFilter() {
        return new HttpRequestLoggingWebFilter();
    }
}
