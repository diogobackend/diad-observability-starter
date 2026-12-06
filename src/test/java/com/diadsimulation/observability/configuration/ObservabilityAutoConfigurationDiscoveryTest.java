package com.diadsimulation.observability.configuration;

import com.diadsimulation.observability.properties.ObservabilityProperties;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Configuration;

import static org.assertj.core.api.Assertions.assertThat;

class ObservabilityAutoConfigurationDiscoveryTest {

    private static final String DISABLED_PROPERTY = "diad.observability.enabled=false";

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withUserConfiguration(TestConfiguration.class);

    @Test
    void shouldDiscoverObservabilityAutoConfigurationAutomatically() {
        contextRunner.run(context -> {
            assertThat(context).hasNotFailed();
            assertThat(context).hasSingleBean(ObservabilityAutoConfiguration.class);
            assertThat(context).hasSingleBean(ObservabilityProperties.class);
        });
    }

    @Test
    void shouldNotLoadObservabilityAutoConfigurationWhenDisabled() {
        contextRunner
                .withPropertyValues(DISABLED_PROPERTY)
                .run(context -> {
                    assertThat(context).hasNotFailed();
                    assertThat(context).doesNotHaveBean(ObservabilityAutoConfiguration.class);
                    assertThat(context).doesNotHaveBean(ObservabilityProperties.class);
                });
    }

    @Configuration(proxyBeanMethods = false)
    @EnableAutoConfiguration
    static class TestConfiguration {
    }
}
