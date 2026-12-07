package com.diadsimulation.observability.configuration;

import com.diadsimulation.observability.filter.CorrelationIdFilter;
import com.diadsimulation.observability.filter.HttpRequestLoggingFilter;
import jakarta.servlet.Filter;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.core.Ordered;

@AutoConfiguration(after = ObservabilityAutoConfiguration.class)
@ConditionalOnClass(Filter.class)
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
@ConditionalOnProperty(
        prefix = "diad.observability",
        name = {"enabled", "logging.enabled"},
        havingValue = "true",
        matchIfMissing = true
)
public class HttpRequestLoggingConfiguration {

    private static final int CORRELATION_FILTER_ORDER =
            Ordered.HIGHEST_PRECEDENCE + 10;

    private static final int HTTP_LOGGING_FILTER_ORDER =
            CORRELATION_FILTER_ORDER + 1;

    @Bean
    @ConditionalOnMissingBean
    public HttpRequestLoggingFilter httpRequestLoggingFilter() {
        return new HttpRequestLoggingFilter();
    }

    @Bean
    @ConditionalOnMissingBean(name = "correlationIdFilterRegistration")
    @ConditionalOnProperty(
            prefix = "diad.observability.correlation",
            name = "enabled",
            havingValue = "true",
            matchIfMissing = true
    )
    public FilterRegistrationBean<CorrelationIdFilter> correlationIdFilterRegistration(
            CorrelationIdFilter filter
    ) {
        var registration = new FilterRegistrationBean<>(filter);

        registration.setOrder(CORRELATION_FILTER_ORDER);

        return registration;
    }

    @Bean
    @ConditionalOnMissingBean(name = "httpRequestLoggingFilterRegistration")
    public FilterRegistrationBean<HttpRequestLoggingFilter> httpRequestLoggingFilterRegistration(
            HttpRequestLoggingFilter filter
    ) {
        var registration = new FilterRegistrationBean<>(filter);

        registration.setOrder(HTTP_LOGGING_FILTER_ORDER);

        return registration;
    }
}
