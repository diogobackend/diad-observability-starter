package com.diadsimulation.observability.logging;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.reflect.MethodSignature;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(OutputCaptureExtension.class)
class LogExecutionAspectTest {

    private final LogExecutionAspect aspect = new LogExecutionAspect();

    private final ProceedingJoinPoint joinPoint =
            mock(ProceedingJoinPoint.class);

    private final MethodSignature signature =
            mock(MethodSignature.class);

    @BeforeEach
    void setUp() {
        when(joinPoint.getSignature()).thenReturn(signature);
        when(joinPoint.getTarget()).thenReturn(new TestUseCase());
        when(joinPoint.getArgs()).thenReturn(new Object[0]);
        when(signature.getName()).thenReturn("execute");
        when(signature.getParameterNames()).thenReturn(new String[0]);
    }

    @Test
    void shouldPreserveOriginalResult() throws Throwable {
        when(joinPoint.proceed()).thenReturn("success");

        assertThat(aspect.logExecution(joinPoint))
                .isEqualTo("success");
    }

    @Test
    void shouldPreserveNullResult() throws Throwable {
        when(joinPoint.proceed()).thenReturn(null);

        assertThat(aspect.logExecution(joinPoint))
                .isNull();
    }

    @Test
    void shouldPreserveOriginalException() throws Throwable {
        var exception = new IllegalStateException("Business error");

        when(joinPoint.proceed()).thenThrow(exception);

        assertThatThrownBy(() -> aspect.logExecution(joinPoint))
                .isSameAs(exception);
    }

    @Test
    void shouldLogExecutionSuccessfully(CapturedOutput output)
            throws Throwable {
        when(joinPoint.proceed()).thenReturn("success");

        aspect.logExecution(joinPoint);

        assertThat(output.getAll())
                .contains("INFO")
                .contains("TestUseCase.execute")
                .contains("Duration:")
                .contains("Params:")
                .contains("Result:")
                .contains("success");
    }

    @Test
    void shouldLogExecutionFailure(CapturedOutput output)
            throws Throwable {
        when(joinPoint.proceed())
                .thenThrow(new IllegalStateException("Business error"));

        assertThatThrownBy(() -> aspect.logExecution(joinPoint))
                .isInstanceOf(IllegalStateException.class);

        assertThat(output.getAll())
                .contains("ERROR")
                .contains("TestUseCase.execute")
                .contains("IllegalStateException")
                .doesNotContain("Business error");
    }

    @Test
    void shouldMaskSensitiveParameters(CapturedOutput output)
            throws Throwable {
        when(signature.getParameterNames())
                .thenReturn(new String[]{"password"});

        when(joinPoint.getArgs())
                .thenReturn(new Object[]{"secret-password-value"});

        aspect.logExecution(joinPoint);

        assertThat(output.getAll())
                .contains("[REDACTED]")
                .doesNotContain("secret-password-value");
    }

    @Test
    void shouldOmitUnnamedParameters(CapturedOutput output)
            throws Throwable {
        when(signature.getParameterNames()).thenReturn(null);

        when(joinPoint.getArgs())
                .thenReturn(new Object[]{"unknown-value"});

        aspect.logExecution(joinPoint);

        assertThat(output.getAll())
                .contains("[OMITTED]")
                .doesNotContain("unknown-value");
    }

    @Test
    void shouldOmitParametersWithoutMatchingName(CapturedOutput output)
            throws Throwable {
        when(signature.getParameterNames())
                .thenReturn(new String[]{"email"});

        when(joinPoint.getArgs())
                .thenReturn(new Object[]{"joao@email.com", "unknown-value"});

        aspect.logExecution(joinPoint);

        assertThat(output.getAll())
                .contains("joao@email.com")
                .contains("[OMITTED]")
                .doesNotContain("unknown-value");
    }

    private static class TestUseCase {
    }
}
