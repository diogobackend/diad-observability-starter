package com.diadsimulation.observability.configuration;

import com.diadsimulation.observability.async.MdcTaskDecorator;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.FilteredClassLoader;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.core.task.TaskDecorator;

import static org.assertj.core.api.Assertions.assertThat;

class AsyncObservabilityConfigurationTest {

    private static final String OBSERVABILITY_DISABLED = "diad.observability.enabled=false";
    private static final String CORRELATION_DISABLED = "diad.observability.correlation.enabled=false";
    private static final String OBSERVABILITY_ENABLED = "diad.observability.enabled=true";
    private static final String CORRELATION_ENABLED = "diad.observability.correlation.enabled=true";

    private final ApplicationContextRunner contextRunner =
            new ApplicationContextRunner()
                    .withConfiguration(
                            AutoConfigurations.of(AsyncObservabilityConfiguration.class)
                    );

    @Test
    void shouldRegisterMdcTaskDecoratorByDefault() {
        contextRunner.run(context ->
                assertThat(context).hasSingleBean(MdcTaskDecorator.class));
    }

    @Test
    void shouldRegisterTaskDecoratorInterface() {
        contextRunner.run(context ->
                assertThat(context).hasSingleBean(TaskDecorator.class));
    }

    @Test
    void shouldNotRegisterDecoratorWhenObservabilityIsDisabled() {
        contextRunner.withPropertyValues(OBSERVABILITY_DISABLED)
                .run(context ->
                        assertThat(context).doesNotHaveBean(MdcTaskDecorator.class));
    }

    @Test
    void shouldNotRegisterDecoratorWhenCorrelationIsDisabled() {
        contextRunner.withPropertyValues(CORRELATION_DISABLED)
                .run(context ->
                        assertThat(context).doesNotHaveBean(MdcTaskDecorator.class));
    }

    @Test
    void shouldRegisterDecoratorWhenExplicitlyEnabled() {
        contextRunner.withPropertyValues(OBSERVABILITY_ENABLED, CORRELATION_ENABLED)
                .run(context ->
                        assertThat(context).hasSingleBean(MdcTaskDecorator.class));
    }

    @Test
    void shouldPreserveCustomTaskDecorator() {
        TaskDecorator customDecorator = runnable -> runnable;

        contextRunner.withBean(TaskDecorator.class, () -> customDecorator)
                .run(context ->
                        assertThat(context.getBean(TaskDecorator.class))
                                .isSameAs(customDecorator));
    }

    @Test
    void shouldNotRegisterDefaultDecoratorWhenCustomDecoratorExists() {
        TaskDecorator customDecorator = runnable -> runnable;

        contextRunner.withBean(TaskDecorator.class, () -> customDecorator)
                .run(context ->
                        assertThat(context).doesNotHaveBean(MdcTaskDecorator.class));
    }

    @Test
    void shouldNotLoadConfigurationWhenTaskDecoratorIsMissing() {
        contextRunner.withClassLoader(new FilteredClassLoader(TaskDecorator.class))
                .run(context ->
                        assertThat(context).doesNotHaveBean(AsyncObservabilityConfiguration.class));
    }
}
