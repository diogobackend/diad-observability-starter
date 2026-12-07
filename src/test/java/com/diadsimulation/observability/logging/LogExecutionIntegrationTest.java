package com.diadsimulation.observability.logging;

import com.diadsimulation.observability.annotation.LogExecution;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(OutputCaptureExtension.class)
class LogExecutionIntegrationTest {

    private final ApplicationContextRunner contextRunner =
            new ApplicationContextRunner()
                    .withUserConfiguration(TestConfiguration.class);

    @Test
    void shouldInterceptMainMethodWhenClassIsAnnotated(
            CapturedOutput output
    ) {
        contextRunner.run(context -> {
            var useCase = context.getBean(TestUseCase.class);

            assertThat(useCase.execute()).isEqualTo("success");

            assertThat(output.getAll())
                    .contains("TestUseCase.execute")
                    .contains("Duration:")
                    .contains("Params:")
                    .contains("Result:");
        });
    }

    @Test
    void shouldNotInterceptOtherMethodsWhenOnlyClassIsAnnotated(
            CapturedOutput output
    ) {
        contextRunner.run(context -> {
            var useCase = context.getBean(TestUseCase.class);

            useCase.validate();

            assertThat(output.getAll())
                    .doesNotContain("TestUseCase.validate");
        });
    }

    @Test
    void shouldInterceptExplicitlyAnnotatedMethod(
            CapturedOutput output
    ) {
        contextRunner.run(context -> {
            var service = context.getBean(TestService.class);

            service.process();

            assertThat(output.getAll())
                    .contains("TestService.process");
        });
    }

    @Test
    void shouldNotDuplicateLogsWhenClassAndMethodAreAnnotated(
            CapturedOutput output
    ) {
        contextRunner.run(context -> {
            var useCase = context.getBean(DoubleAnnotatedUseCase.class);

            useCase.execute();

            assertThat(output.getAll())
                    .containsOnlyOnce("DoubleAnnotatedUseCase.execute");
        });
    }

    @Test
    void shouldNotInterceptNonAnnotatedMethods(
            CapturedOutput output
    ) {
        contextRunner.run(context -> {
            var service = context.getBean(TestService.class);

            service.validate();

            assertThat(output.getAll())
                    .doesNotContain("TestService.validate");
        });
    }

    @Configuration(proxyBeanMethods = false)
    @EnableAspectJAutoProxy(proxyTargetClass = true)
    static class TestConfiguration {

        @Bean
        LogExecutionAspect logExecutionAspect() {
            return new LogExecutionAspect();
        }

        @Bean
        TestUseCase testUseCase() {
            return new TestUseCase();
        }

        @Bean
        TestService testService() {
            return new TestService();
        }

        @Bean
        DoubleAnnotatedUseCase doubleAnnotatedUseCase() {
            return new DoubleAnnotatedUseCase();
        }
    }

    @LogExecution
    static class TestUseCase {

        public String execute() {
            return "success";
        }

        public void validate() {
        }
    }

    static class TestService {

        @LogExecution
        public String process() {
            return "processed";
        }

        public void validate() {
        }
    }

    @LogExecution
    static class DoubleAnnotatedUseCase {

        @LogExecution
        public String execute() {
            return "success";
        }
    }
}
