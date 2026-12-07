package com.diadsimulation.observability.configuration;

import com.diadsimulation.observability.filter.CorrelationIdWebFilter;
import com.diadsimulation.observability.filter.HttpRequestLoggingWebFilter;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.boot.test.context.runner.ReactiveWebApplicationContextRunner;
import org.springframework.boot.test.context.runner.WebApplicationContextRunner;
import org.springframework.web.server.WebFilter;

import static org.assertj.core.api.Assertions.assertThat;

class HttpRequestLoggingReactiveConfigurationTest {

    private static final String OBSERVABILITY_DISABLED = "diad.observability.enabled=false";
    private static final String LOGGING_DISABLED = "diad.observability.logging.enabled=false";
    private static final String CORRELATION_DISABLED = "diad.observability.correlation.enabled=false";

    private final AutoConfigurations configurations = AutoConfigurations.of(
            ObservabilityAutoConfiguration.class,
            CorrelationIdReactiveConfiguration.class,
            HttpRequestLoggingReactiveConfiguration.class
    );

    private final ReactiveWebApplicationContextRunner contextRunner =
            new ReactiveWebApplicationContextRunner()
                    .withConfiguration(configurations);

    @Test
    void shouldRegisterHttpLoggingWebFilterByDefault() {
        contextRunner.run(context ->
                assertThat(context).hasSingleBean(HttpRequestLoggingWebFilter.class));
    }

    @Test
    void shouldNotRegisterFilterWhenObservabilityIsDisabled() {
        contextRunner.withPropertyValues(OBSERVABILITY_DISABLED)
                .run(context ->
                        assertThat(context).doesNotHaveBean(HttpRequestLoggingWebFilter.class));
    }

    @Test
    void shouldNotRegisterFilterWhenLoggingIsDisabled() {
        contextRunner.withPropertyValues(LOGGING_DISABLED)
                .run(context ->
                        assertThat(context).doesNotHaveBean(HttpRequestLoggingWebFilter.class));
    }

    @Test
    void shouldRegisterHttpLoggingWhenCorrelationIsDisabled() {
        contextRunner.withPropertyValues(CORRELATION_DISABLED)
                .run(context ->
                        assertThat(context)
                                .hasSingleBean(HttpRequestLoggingWebFilter.class)
                                .doesNotHaveBean(CorrelationIdWebFilter.class));
    }

    @Test
    void shouldNotRegisterFilterInNonWebApplication() {
        new ApplicationContextRunner()
                .withConfiguration(configurations)
                .run(context ->
                        assertThat(context).doesNotHaveBean(HttpRequestLoggingWebFilter.class));
    }

    @Test
    void shouldNotRegisterFilterInServletApplication() {
        new WebApplicationContextRunner()
                .withConfiguration(configurations)
                .run(context ->
                        assertThat(context).doesNotHaveBean(HttpRequestLoggingWebFilter.class));
    }

    @Test
    void shouldPreserveCustomHttpLoggingWebFilter() {
        var customFilter = new HttpRequestLoggingWebFilter();

        contextRunner.withBean(HttpRequestLoggingWebFilter.class, () -> customFilter)
                .run(context ->
                        assertThat(context.getBean(HttpRequestLoggingWebFilter.class))
                                .isSameAs(customFilter));
    }

    @Test
    void shouldExecuteHttpLoggingAfterCorrelationFilter() {
        contextRunner.run(context ->
                validateFilterOrder(context.getBeanProvider(WebFilter.class).orderedStream().toList()));
    }

    private void validateFilterOrder(java.util.List<WebFilter> filters) {
        assertThat(filters)
                .hasSize(2);

        assertThat(filters.get(0))
                .isInstanceOf(CorrelationIdWebFilter.class);

        assertThat(filters.get(1))
                .isInstanceOf(HttpRequestLoggingWebFilter.class);
    }
}
