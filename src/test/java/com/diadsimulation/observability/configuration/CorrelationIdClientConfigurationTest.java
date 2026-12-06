package com.diadsimulation.observability.configuration;

import com.diadsimulation.observability.tracing.CorrelationIdInterceptor;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.restclient.RestClientCustomizer;
import org.springframework.boot.restclient.RestTemplateCustomizer;
import org.springframework.boot.test.context.FilteredClassLoader;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestTemplate;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class CorrelationIdClientConfigurationTest {

    private static final String OBSERVABILITY_DISABLED = "diad.observability.enabled=false";
    private static final String CORRELATION_DISABLED = "diad.observability.correlation.enabled=false";
    private static final String CUSTOM_HEADER_NAME = "X-Request-ID";

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(
                    ObservabilityAutoConfiguration.class,
                    CorrelationIdClientConfiguration.class
            ));

    @Test
    void shouldRegisterClientComponentsByDefault() {
        contextRunner.run(context -> {
            assertThat(context).hasSingleBean(CorrelationIdInterceptor.class);
            assertThat(context).hasSingleBean(RestClientCustomizer.class);
            assertThat(context).hasSingleBean(RestTemplateCustomizer.class);
        });
    }

    @Test
    void shouldNotRegisterComponentsWhenObservabilityIsDisabled() {
        contextRunner
                .withPropertyValues(OBSERVABILITY_DISABLED)
                .run(context -> {
                    assertThat(context).doesNotHaveBean(CorrelationIdInterceptor.class);
                    assertThat(context).doesNotHaveBean(RestClientCustomizer.class);
                    assertThat(context).doesNotHaveBean(RestTemplateCustomizer.class);
                });
    }

    @Test
    void shouldNotRegisterComponentsWhenCorrelationIsDisabled() {
        contextRunner
                .withPropertyValues(CORRELATION_DISABLED)
                .run(context -> {
                    assertThat(context).doesNotHaveBean(CorrelationIdInterceptor.class);
                    assertThat(context).doesNotHaveBean(RestClientCustomizer.class);
                    assertThat(context).doesNotHaveBean(RestTemplateCustomizer.class);
                });
    }

    @Test
    void shouldNotLoadConfigurationWhenClientDependenciesAreMissing() {
        contextRunner
                .withClassLoader(new FilteredClassLoader(RestClientCustomizer.class))
                .run(context -> {
                    assertThat(context).hasNotFailed();
                    assertThat(context).doesNotHaveBean(CorrelationIdClientConfiguration.class);
                    assertThat(context).doesNotHaveBean(CorrelationIdInterceptor.class);
                });
    }

    @Test
    void shouldPreserveCustomInterceptor() {
        var interceptor = new CorrelationIdInterceptor(CUSTOM_HEADER_NAME);

        contextRunner
                .withBean(CorrelationIdInterceptor.class, () -> interceptor)
                .run(context -> {
                    assertThat(context).hasSingleBean(CorrelationIdInterceptor.class);
                    assertThat(context.getBean(CorrelationIdInterceptor.class))
                            .isSameAs(interceptor);
                });
    }

    @Test
    void shouldCustomizeRestClient() {
        contextRunner.run(context -> {
            var builder = mock(RestClient.Builder.class);
            var interceptor = context.getBean(CorrelationIdInterceptor.class);
            var customizer = context.getBean(RestClientCustomizer.class);

            customizer.customize(builder);

            verify(builder).requestInterceptor(interceptor);
        });
    }

    @Test
    void shouldCustomizeRestTemplate() {
        contextRunner.run(context -> {
            var restTemplate = new RestTemplate();
            var interceptor = context.getBean(CorrelationIdInterceptor.class);
            var customizer = context.getBean(RestTemplateCustomizer.class);

            customizer.customize(restTemplate);

            assertThat(restTemplate.getInterceptors())
                    .contains(interceptor);
        });
    }
}
