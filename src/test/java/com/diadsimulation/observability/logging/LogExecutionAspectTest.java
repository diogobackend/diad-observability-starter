package com.diadsimulation.observability.logging;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.reflect.MethodSignature;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class LogExecutionAspectTest {

    private final LogExecutionAspect aspect = new LogExecutionAspect();

    private final ProceedingJoinPoint joinPoint =
            mock(ProceedingJoinPoint.class);

    private final MethodSignature signature =
            mock(MethodSignature.class);

    private final Logger logger =
            (Logger) LoggerFactory.getLogger(TestUseCase.class);

    private final ListAppender<ILoggingEvent> appender =
            new ListAppender<>();

    @BeforeEach
    void setUp() {
        appender.start();
        logger.addAppender(appender);

        when(joinPoint.getSignature()).thenReturn(signature);
        when(joinPoint.getTarget()).thenReturn(new TestUseCase());
        when(joinPoint.getArgs()).thenReturn(new Object[0]);
        when(signature.getName()).thenReturn("execute");
        when(signature.getParameterNames()).thenReturn(new String[0]);

        LoggingContext.put("traceId", "trace-123");
        LoggingContext.put("spanId", "span-456");
    }

    @AfterEach
    void tearDown() {
        logger.detachAppender(appender);
        appender.stop();
        LoggingContext.clear();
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
    void shouldLogExecutionSuccessfully() throws Throwable {
        when(joinPoint.proceed()).thenReturn("success");

        aspect.logExecution(joinPoint);

        assertThat(logMessage())
                .contains("[INFO] [")
                .contains("[traceId=trace-123 | spanId=span-456]")
                .contains("TestUseCase.execute | Duration:")
                .contains("| Params: {} | Result: \"success\"");
    }

    @Test
    void shouldLogExecutionFailure() {
        whenExecutionFails();

        assertThatThrownBy(() -> aspect.logExecution(joinPoint))
                .isInstanceOf(IllegalStateException.class);

        assertThat(logMessage())
                .contains("[ERROR] [")
                .contains("TestUseCase.execute | Duration:")
                .contains("| Params: {} | Exception: IllegalStateException")
                .doesNotContain("Business error");
    }

    @Test
    void shouldFormatNamedParameters() throws Throwable {
        when(signature.getParameterNames())
                .thenReturn(new String[]{"email", "login", "password"});

        when(joinPoint.getArgs())
                .thenReturn(new Object[]{null, "diogodev7", "secret-value"});

        aspect.logExecution(joinPoint);

        assertThat(logMessage())
                .contains("Params: {email: null, login: \"diogodev7\", "
                        + "password: [REDACTED]}")
                .doesNotContain("secret-value");
    }

    @Test
    void shouldFormatAndMaskResult() throws Throwable {
        when(joinPoint.proceed())
                .thenReturn(new AuthenticationTokens(
                        "secret-access-token",
                        "secret-refresh-token"
                ));

        aspect.logExecution(joinPoint);

        assertThat(logMessage())
                .contains("Result: AuthenticationTokens "
                        + "{accessToken: [REDACTED], refreshToken: [REDACTED]}")
                .doesNotContain("secret-access-token")
                .doesNotContain("secret-refresh-token");
    }

    @Test
    void shouldOmitUnnamedParameters() throws Throwable {
        when(signature.getParameterNames()).thenReturn(null);

        when(joinPoint.getArgs())
                .thenReturn(new Object[]{"unknown-value"});

        aspect.logExecution(joinPoint);

        assertThat(logMessage())
                .contains("Params: {[OMITTED]}")
                .doesNotContain("unknown-value");
    }

    @Test
    void shouldOmitParametersWithoutMatchingName() throws Throwable {
        when(signature.getParameterNames())
                .thenReturn(new String[]{"email"});

        when(joinPoint.getArgs())
                .thenReturn(new Object[]{"joao@email.com", "unknown-value"});

        aspect.logExecution(joinPoint);

        assertThat(logMessage())
                .contains("Params: {email: \"joao@email.com\", [OMITTED]}")
                .doesNotContain("unknown-value");
    }

    private void whenExecutionFails() {
        try {
            when(joinPoint.proceed())
                    .thenThrow(new IllegalStateException("Business error"));
        } catch (Throwable exception) {
            throw new AssertionError(exception);
        }
    }

    private String logMessage() {
        assertThat(appender.list).hasSize(1);

        return appender.list.getFirst().getFormattedMessage();
    }

    private static class TestUseCase {
    }

    private record AuthenticationTokens(
            String accessToken,
            String refreshToken
    ) {
    }
}

