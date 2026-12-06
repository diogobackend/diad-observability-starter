package com.diadsimulation.observability.configuration;

import com.diadsimulation.observability.filter.CorrelationIdWebFilter;
import com.diadsimulation.observability.tracing.CorrelationIdGenerator;
import com.diadsimulation.observability.tracing.CorrelationIdWebClientFilter;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.FilteredClassLoader;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.boot.test.context.runner.ReactiveWebApplicationContextRunner;
import org.springframework.boot.webclient.WebClientCustomizer;
import org.springframework.web.reactive.function.client.WebClient;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class CorrelationIdReactiveConfigurationTest {

    private static final String OBSERVABILITY_DISABLED = "diad.observability.enabled=false";
    private static final String CORRELATION_DISABLED = "diad.observability.correlation.enabled=false";
    private static final String CUSTOM_HEADER_NAME = "X-Request-ID";

    private final ApplicationContextRunner contextRunner =
            new ApplicationContextRunner()
                    .withConfiguration(AutoConfigurations.of(
                            ObservabilityAutoConfiguration.class,
                            CorrelationIdReactiveConfiguration.class
                    ));

    private final ReactiveWebApplicationContextRunner reactiveContextRunner =
            new ReactiveWebApplicationContextRunner()
                    .withConfiguration(AutoConfigurations.of(
                            ObservabilityAutoConfiguration.class,
                            CorrelationIdReactiveConfiguration.class
                    ));

    @Test
    void shouldRegisterReactiveComponentsByDefault() {
        reactiveContextRunner.run(context -> {
            assertThat(context).hasSingleBean(CorrelationIdGenerator.class);
            assertThat(context).hasSingleBean(CorrelationIdWebFilter.class);
            assertThat(context).hasSingleBean(CorrelationIdWebClientFilter.class);
            assertThat(context).hasSingleBean(WebClientCustomizer.class);
        });
    }

    @Test
    void shouldRegisterOnlyClientComponentsInNonReactiveApplication() {
        contextRunner.run(context -> {
            assertThat(context).doesNotHaveBean(CorrelationIdWebFilter.class);
            assertThat(context).hasSingleBean(CorrelationIdWebClientFilter.class);
            assertThat(context).hasSingleBean(WebClientCustomizer.class);
        });
    }

    @Test
    void shouldNotRegisterComponentsWhenObservabilityIsDisabled() {
        reactiveContextRunner
                .withPropertyValues(OBSERVABILITY_DISABLED)
                .run(context -> {
                    assertThat(context).doesNotHaveBean(CorrelationIdWebFilter.class);
                    assertThat(context).doesNotHaveBean(CorrelationIdWebClientFilter.class);
                    assertThat(context).doesNotHaveBean(WebClientCustomizer.class);
                });
    }

    @Test
    void shouldNotRegisterComponentsWhenCorrelationIsDisabled() {
        reactiveContextRunner
                .withPropertyValues(CORRELATION_DISABLED)
                .run(context -> {
                    assertThat(context).doesNotHaveBean(CorrelationIdWebFilter.class);
                    assertThat(context).doesNotHaveBean(CorrelationIdWebClientFilter.class);
                    assertThat(context).doesNotHaveBean(WebClientCustomizer.class);
                });
    }

    @Test
    void shouldNotRegisterClientComponentsWhenWebClientIsMissing() {
        reactiveContextRunner
                .withClassLoader(new FilteredClassLoader(WebClient.class))
                .run(context -> {
                    assertThat(context).hasNotFailed();
                    assertThat(context).hasSingleBean(CorrelationIdWebFilter.class);
                    assertThat(context).doesNotHaveBean(CorrelationIdWebClientFilter.class);
                    assertThat(context).doesNotHaveBean(WebClientCustomizer.class);
                });
    }

    @Test
    void shouldPreserveCustomWebFilter() {
        var customFilter = new CorrelationIdWebFilter(
                new CorrelationIdGenerator(),
                CUSTOM_HEADER_NAME
        );

        reactiveContextRunner
                .withBean(CorrelationIdWebFilter.class, () -> customFilter)
                .run(context -> {
                    assertThat(context).hasSingleBean(CorrelationIdWebFilter.class);
                    assertThat(context.getBean(CorrelationIdWebFilter.class))
                            .isSameAs(customFilter);
                });
    }

    @Test
    void shouldPreserveCustomWebClientFilter() {
        var customFilter = new CorrelationIdWebClientFilter(CUSTOM_HEADER_NAME);

        reactiveContextRunner
                .withBean(CorrelationIdWebClientFilter.class, () -> customFilter)
                .run(context -> {
                    assertThat(context).hasSingleBean(CorrelationIdWebClientFilter.class);
                    assertThat(context.getBean(CorrelationIdWebClientFilter.class))
                            .isSameAs(customFilter);
                });
    }

    @Test
    void shouldCustomizeWebClient() {
        reactiveContextRunner.run(context -> {
            var builder = mock(WebClient.Builder.class);
            var filter = context.getBean(CorrelationIdWebClientFilter.class);
            var customizer = context.getBean(WebClientCustomizer.class);

            customizer.customize(builder);

            verify(builder).filter(filter);
        });
    }
}
