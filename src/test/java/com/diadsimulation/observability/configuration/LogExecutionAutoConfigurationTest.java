package com.diadsimulation.observability.configuration;

import com.diadsimulation.observability.logging.LogExecutionAspect;
import org.aspectj.lang.annotation.Aspect;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.FilteredClassLoader;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import static org.assertj.core.api.Assertions.assertThat;

class LogExecutionAutoConfigurationTest {

    private final ApplicationContextRunner contextRunner =
            new ApplicationContextRunner()
                    .withConfiguration(AutoConfigurations.of(
                            LogExecutionAutoConfiguration.class
                    ));

    @Test
    void shouldRegisterAspectByDefault() {
        contextRunner.run(context ->
                assertThat(context)
                        .hasSingleBean(LogExecutionAspect.class)
        );
    }

    @Test
    void shouldRegisterAspectWhenExplicitlyEnabled() {
        contextRunner
                .withPropertyValues(
                        "diad.observability.enabled=true",
                        "diad.observability.logging.enabled=true"
                )
                .run(context ->
                        assertThat(context)
                                .hasSingleBean(LogExecutionAspect.class)
                );
    }

    @Test
    void shouldNotRegisterAspectWhenObservabilityIsDisabled() {
        contextRunner
                .withPropertyValues("diad.observability.enabled=false")
                .run(context ->
                        assertThat(context)
                                .doesNotHaveBean(LogExecutionAspect.class)
                );
    }

    @Test
    void shouldNotRegisterAspectWhenLoggingIsDisabled() {
        contextRunner
                .withPropertyValues("diad.observability.logging.enabled=false")
                .run(context ->
                        assertThat(context)
                                .doesNotHaveBean(LogExecutionAspect.class)
                );
    }

    @Test
    void shouldPreserveCustomAspect() {
        var customAspect = new LogExecutionAspect();

        contextRunner
                .withBean(LogExecutionAspect.class, () -> customAspect)
                .run(context -> {
                    assertThat(context)
                            .hasSingleBean(LogExecutionAspect.class);

                    assertThat(context.getBean(LogExecutionAspect.class))
                            .isSameAs(customAspect);
                });
    }

    @Test
    void shouldNotLoadConfigurationWhenAspectJIsMissing() {
        contextRunner
                .withClassLoader(new FilteredClassLoader(Aspect.class))
                .run(context ->
                        assertThat(context)
                                .doesNotHaveBean(LogExecutionAspect.class)
                );
    }
}
