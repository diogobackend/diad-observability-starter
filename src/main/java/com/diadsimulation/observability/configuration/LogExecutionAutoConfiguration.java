package com.diadsimulation.observability.configuration;

import com.diadsimulation.observability.logging.LogExecutionAspect;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;

@AutoConfiguration
@ConditionalOnClass(Aspect.class)
@ConditionalOnProperty(
        prefix = "diad.observability",
        name = {"enabled", "logging.enabled"},
        havingValue = "true",
        matchIfMissing = true
)
public class LogExecutionAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public LogExecutionAspect logExecutionAspect() {
        return new LogExecutionAspect();
    }
}
