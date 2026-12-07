package com.diadsimulation.observability.configuration;

import com.diadsimulation.observability.async.MdcTaskDecorator;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.core.task.TaskDecorator;

@AutoConfiguration(after = ObservabilityAutoConfiguration.class)
@ConditionalOnClass(TaskDecorator.class)
@ConditionalOnProperty(
        prefix = "diad.observability",
        name = {"enabled", "correlation.enabled"},
        havingValue = "true",
        matchIfMissing = true
)
public class AsyncObservabilityConfiguration {

    @Bean
    @ConditionalOnMissingBean(TaskDecorator.class)
    public MdcTaskDecorator mdcTaskDecorator() {
        return new MdcTaskDecorator();
    }
}
