package com.diadsimulation.observability.configuration;

import com.diadsimulation.observability.filter.CorrelationIdFilter;
import com.diadsimulation.observability.filter.HttpRequestLoggingFilter;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.boot.test.context.runner.WebApplicationContextRunner;
import org.springframework.boot.web.servlet.FilterRegistrationBean;

import static org.assertj.core.api.Assertions.assertThat;

class HttpRequestLoggingConfigurationTest {

    private static final String CORRELATION_REGISTRATION = "correlationIdFilterRegistration";
    private static final String HTTP_LOGGING_REGISTRATION = "httpRequestLoggingFilterRegistration";
    private static final String OBSERVABILITY_DISABLED = "diad.observability.enabled=false";
    private static final String LOGGING_DISABLED = "diad.observability.logging.enabled=false";
    private static final String CORRELATION_DISABLED = "diad.observability.correlation.enabled=false";

    private final AutoConfigurations configurations = AutoConfigurations.of(
            ObservabilityAutoConfiguration.class,
            HttpRequestLoggingConfiguration.class
    );

    private final WebApplicationContextRunner contextRunner =
            new WebApplicationContextRunner().withConfiguration(configurations);

    @Test
    void shouldRegisterHttpLoggingFilterByDefault() {
        contextRunner.run(context ->
                assertThat(context).hasSingleBean(HttpRequestLoggingFilter.class));
    }

    @Test
    void shouldRegisterHttpLoggingFilterRegistration() {
        contextRunner.run(context ->
                assertThat(context).hasBean(HTTP_LOGGING_REGISTRATION));
    }

    @Test
    void shouldRegisterCorrelationFilterRegistration() {
        contextRunner.run(context ->
                assertThat(context).hasBean(CORRELATION_REGISTRATION));
    }

    @Test
    void shouldExecuteHttpLoggingAfterCorrelationFilter() {
        contextRunner.run(context -> validateFilterOrder(
                context.getBean(CORRELATION_REGISTRATION, FilterRegistrationBean.class),
                context.getBean(HTTP_LOGGING_REGISTRATION, FilterRegistrationBean.class)
        ));
    }

    @Test
    void shouldNotRegisterFilterWhenObservabilityIsDisabled() {
        contextRunner.withPropertyValues(OBSERVABILITY_DISABLED)
                .run(context ->
                        assertThat(context).doesNotHaveBean(HttpRequestLoggingFilter.class));
    }

    @Test
    void shouldNotRegisterFilterWhenLoggingIsDisabled() {
        contextRunner.withPropertyValues(LOGGING_DISABLED)
                .run(context ->
                        assertThat(context).doesNotHaveBean(HttpRequestLoggingFilter.class));
    }

    @Test
    void shouldRegisterHttpLoggingWhenCorrelationIsDisabled() {
        contextRunner.withPropertyValues(CORRELATION_DISABLED)
                .run(context ->
                        assertThat(context)
                                .hasSingleBean(HttpRequestLoggingFilter.class)
                                .doesNotHaveBean(CorrelationIdFilter.class)
                                .doesNotHaveBean(CORRELATION_REGISTRATION));
    }

    @Test
    void shouldNotRegisterFilterInNonWebApplication() {
        new ApplicationContextRunner()
                .withConfiguration(configurations)
                .run(context ->
                        assertThat(context).doesNotHaveBean(HttpRequestLoggingFilter.class));
    }

    @Test
    void shouldPreserveCustomHttpLoggingFilter() {
        var customFilter = new HttpRequestLoggingFilter();

        contextRunner.withBean(HttpRequestLoggingFilter.class, () -> customFilter)
                .run(context ->
                        assertThat(context.getBean(HttpRequestLoggingFilter.class))
                                .isSameAs(customFilter));
    }

    private void validateFilterOrder(
            FilterRegistrationBean<?> correlationRegistration,
            FilterRegistrationBean<?> loggingRegistration
    ) {
        assertThat(correlationRegistration.getFilter())
                .isInstanceOf(CorrelationIdFilter.class);

        assertThat(loggingRegistration.getFilter())
                .isInstanceOf(HttpRequestLoggingFilter.class);

        assertThat(loggingRegistration.getOrder())
                .isGreaterThan(correlationRegistration.getOrder());
    }
}
