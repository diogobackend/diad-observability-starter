package com.diadsimulation.observability.configuration;

import com.diadsimulation.observability.logging.LoggingContext;
import com.diadsimulation.observability.tracing.CorrelationIdFeignInterceptor;
import feign.RequestInterceptor;
import feign.RequestTemplate;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.FilteredClassLoader;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import static com.diadsimulation.observability.constants.LoggingConstants.CORRELATION_ID;
import static org.assertj.core.api.Assertions.assertThat;

class CorrelationIdFeignConfigurationTest {

    private static final String OBSERVABILITY_DISABLED = "diad.observability.enabled=false";
    private static final String CORRELATION_DISABLED = "diad.observability.correlation.enabled=false";
    private static final String HEADER_PROPERTY = "diad.observability.correlation.header-name";
    private static final String DEFAULT_HEADER_NAME = "X-Correlation-ID";
    private static final String CUSTOM_HEADER_NAME = "X-Request-ID";
    private static final String CORRELATION_VALUE = "correlation-123";

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(
                    ObservabilityAutoConfiguration.class,
                    CorrelationIdFeignConfiguration.class
            ));

    @AfterEach
    void tearDown() {
        LoggingContext.clear();
    }

    @Test
    void shouldRegisterFeignInterceptorByDefault() {
        contextRunner.run(context -> {
            assertThat(context).hasSingleBean(CorrelationIdFeignInterceptor.class);
            assertThat(context).hasSingleBean(RequestInterceptor.class);
        });
    }

    @Test
    void shouldNotRegisterInterceptorWhenObservabilityIsDisabled() {
        contextRunner
                .withPropertyValues(OBSERVABILITY_DISABLED)
                .run(context -> {
                    assertThat(context).doesNotHaveBean(CorrelationIdFeignInterceptor.class);
                });
    }

    @Test
    void shouldNotRegisterInterceptorWhenCorrelationIsDisabled() {
        contextRunner
                .withPropertyValues(CORRELATION_DISABLED)
                .run(context -> {
                    assertThat(context).doesNotHaveBean(CorrelationIdFeignInterceptor.class);
                });
    }

    @Test
    void shouldNotLoadConfigurationWhenFeignIsMissing() {
        contextRunner
                .withClassLoader(new FilteredClassLoader(RequestInterceptor.class))
                .run(context -> {
                    assertThat(context).hasNotFailed();
                    assertThat(context).doesNotHaveBean(CorrelationIdFeignConfiguration.class);
                    assertThat(context).doesNotHaveBean(CorrelationIdFeignInterceptor.class);
                });
    }

    @Test
    void shouldPreserveCustomInterceptor() {
        var interceptor = new CorrelationIdFeignInterceptor(CUSTOM_HEADER_NAME);

        contextRunner
                .withBean(CorrelationIdFeignInterceptor.class, () -> interceptor)
                .run(context -> {
                    assertThat(context).hasSingleBean(CorrelationIdFeignInterceptor.class);
                    assertThat(context.getBean(CorrelationIdFeignInterceptor.class))
                            .isSameAs(interceptor);
                });
    }

    @Test
    void shouldConfigureDefaultHeader() {
        contextRunner.run(context -> {
            var interceptor = context.getBean(CorrelationIdFeignInterceptor.class);
            var template = new RequestTemplate();

            LoggingContext.put(CORRELATION_ID, CORRELATION_VALUE);

            interceptor.apply(template);

            assertThat(template.headers().get(DEFAULT_HEADER_NAME))
                    .containsExactly(CORRELATION_VALUE);
        });
    }

    @Test
    void shouldConfigureCustomHeader() {
        contextRunner
                .withPropertyValues(HEADER_PROPERTY + "=" + CUSTOM_HEADER_NAME)
                .run(context -> {
                    var interceptor = context.getBean(CorrelationIdFeignInterceptor.class);
                    var template = new RequestTemplate();

                    LoggingContext.put(CORRELATION_ID, CORRELATION_VALUE);

                    interceptor.apply(template);

                    assertThat(template.headers().get(CUSTOM_HEADER_NAME))
                            .containsExactly(CORRELATION_VALUE);

                    assertThat(template.headers())
                            .doesNotContainKey(DEFAULT_HEADER_NAME);
                });
    }
}
