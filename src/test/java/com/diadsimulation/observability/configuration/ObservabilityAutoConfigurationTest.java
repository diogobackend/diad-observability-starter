package com.diadsimulation.observability.configuration;

import com.diadsimulation.observability.filter.CorrelationIdFilter;
import com.diadsimulation.observability.properties.ObservabilityProperties;
import com.diadsimulation.observability.tracing.CorrelationIdGenerator;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.boot.test.context.runner.WebApplicationContextRunner;

import static org.assertj.core.api.Assertions.assertThat;

class ObservabilityAutoConfigurationTest {

    private static final String ENABLED_PROPERTY = "diad.observability.enabled";
    private static final String CORRELATION_ENABLED_PROPERTY = "diad.observability.correlation.enabled";
    private static final String CORRELATION_HEADER_PROPERTY = "diad.observability.correlation.header-name";
    private static final String LOGGING_ENABLED_PROPERTY = "diad.observability.logging.enabled";
    private static final String DEFAULT_HEADER_NAME = "X-Correlation-ID";
    private static final String CUSTOM_HEADER_NAME = "X-Request-ID";

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(ObservabilityAutoConfiguration.class));

    private final WebApplicationContextRunner webContextRunner = new WebApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(ObservabilityAutoConfiguration.class));

    @Test
    void shouldLoadAutoConfigurationByDefault() {
        contextRunner.run(context -> {
            assertThat(context).hasSingleBean(ObservabilityAutoConfiguration.class);
            assertThat(context).hasSingleBean(ObservabilityProperties.class);
        });
    }

    @Test
    void shouldLoadDefaultProperties() {
        contextRunner.run(context -> {
            var properties = context.getBean(ObservabilityProperties.class);

            assertThat(properties.enabled()).isTrue();
            assertThat(properties.logging().enabled()).isTrue();
            assertThat(properties.logging().structured()).isTrue();
            assertThat(properties.correlation().enabled()).isTrue();
            assertThat(properties.correlation().headerName()).isEqualTo(DEFAULT_HEADER_NAME);
            assertThat(properties.tracing().enabled()).isTrue();
            assertThat(properties.metrics().enabled()).isTrue();
            assertThat(properties.masking().enabled()).isTrue();
        });
    }

    @Test
    void shouldLoadAutoConfigurationWhenExplicitlyEnabled() {
        contextRunner
                .withPropertyValues(ENABLED_PROPERTY + "=true")
                .run(context -> {
                    assertThat(context).hasSingleBean(ObservabilityAutoConfiguration.class);
                    assertThat(context).hasSingleBean(ObservabilityProperties.class);
                });
    }

    @Test
    void shouldNotLoadAutoConfigurationWhenDisabled() {
        contextRunner
                .withPropertyValues(ENABLED_PROPERTY + "=false")
                .run(context -> {
                    assertThat(context).doesNotHaveBean(ObservabilityAutoConfiguration.class);
                    assertThat(context).doesNotHaveBean(ObservabilityProperties.class);
                    assertThat(context).doesNotHaveBean(CorrelationIdGenerator.class);
                    assertThat(context).doesNotHaveBean(CorrelationIdFilter.class);
                });
    }

    @Test
    void shouldOverrideDefaultProperties() {
        contextRunner
                .withPropertyValues(
                        CORRELATION_HEADER_PROPERTY + "=" + CUSTOM_HEADER_NAME,
                        LOGGING_ENABLED_PROPERTY + "=false"
                )
                .run(context -> {
                    var properties = context.getBean(ObservabilityProperties.class);

                    assertThat(properties.correlation().headerName()).isEqualTo(CUSTOM_HEADER_NAME);
                    assertThat(properties.logging().enabled()).isFalse();
                });
    }

    @Test
    void shouldRegisterCorrelationIdGeneratorByDefault() {
        contextRunner.run(context -> {
            assertThat(context).hasSingleBean(CorrelationIdGenerator.class);
        });
    }

    @Test
    void shouldNotRegisterFilterInNonWebApplication() {
        contextRunner.run(context -> {
            assertThat(context).doesNotHaveBean(CorrelationIdFilter.class);
        });
    }

    @Test
    void shouldRegisterCorrelationComponentsInServletApplication() {
        webContextRunner.run(context -> {
            assertThat(context).hasSingleBean(CorrelationIdGenerator.class);
            assertThat(context).hasSingleBean(CorrelationIdFilter.class);
        });
    }

    @Test
    void shouldNotRegisterCorrelationComponentsWhenDisabled() {
        webContextRunner
                .withPropertyValues(CORRELATION_ENABLED_PROPERTY + "=false")
                .run(context -> {
                    assertThat(context).doesNotHaveBean(CorrelationIdGenerator.class);
                    assertThat(context).doesNotHaveBean(CorrelationIdFilter.class);
                });
    }

    @Test
    void shouldNotRegisterCorrelationComponentsWhenObservabilityIsDisabled() {
        webContextRunner
                .withPropertyValues(ENABLED_PROPERTY + "=false")
                .run(context -> {
                    assertThat(context).doesNotHaveBean(CorrelationIdGenerator.class);
                    assertThat(context).doesNotHaveBean(CorrelationIdFilter.class);
                });
    }

    @Test
    void shouldPreserveCustomCorrelationIdGenerator() {
        var customGenerator = new CorrelationIdGenerator();

        webContextRunner
                .withBean(CorrelationIdGenerator.class, () -> customGenerator)
                .run(context -> {
                    assertThat(context).hasSingleBean(CorrelationIdGenerator.class);
                    assertThat(context.getBean(CorrelationIdGenerator.class))
                            .isSameAs(customGenerator);
                });
    }

    @Test
    void shouldPreserveCustomCorrelationIdFilter() {
        var customFilter = new CorrelationIdFilter(
                new CorrelationIdGenerator(),
                CUSTOM_HEADER_NAME
        );

        webContextRunner
                .withBean(CorrelationIdFilter.class, () -> customFilter)
                .run(context -> {
                    assertThat(context).hasSingleBean(CorrelationIdFilter.class);
                    assertThat(context.getBean(CorrelationIdFilter.class))
                            .isSameAs(customFilter);
                });
    }
}
