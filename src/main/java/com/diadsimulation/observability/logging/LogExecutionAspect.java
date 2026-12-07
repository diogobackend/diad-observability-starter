package com.diadsimulation.observability.logging;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.LoggerFactory;

import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.StringJoiner;
import java.util.concurrent.TimeUnit;

import static com.diadsimulation.observability.constants.LoggingConstants.SPAN_ID;
import static com.diadsimulation.observability.constants.LoggingConstants.TRACE_ID;

@Aspect
public class LogExecutionAspect {

    private static final DateTimeFormatter TIMESTAMP_FORMAT =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss.SSS XXX");

    private final ExecutionDataFormatter formatter =
            new ExecutionDataFormatter();

    @Around("@annotation(com.diadsimulation.observability.annotation.LogExecution)"
            + " || (@within(com.diadsimulation.observability.annotation.LogExecution)"
            + " && execution(public * execute(..)))")
    public Object logExecution(ProceedingJoinPoint joinPoint) throws Throwable {
        var signature = (MethodSignature) joinPoint.getSignature();
        var targetClass = joinPoint.getTarget().getClass();
        var logger = LoggerFactory.getLogger(targetClass);

        var operation = targetClass.getSimpleName()
                + "." + signature.getName();

        var params = formatParameters(signature, joinPoint.getArgs());
        var startTime = System.nanoTime();

        try {
            var result = joinPoint.proceed();

            logger.info(
                    "{} | Params: {{{}}} | Result: {{{}}}",
                    formatExecution("INFO", operation, startTime),
                    params,
                    formatter.format("result", result)
            );

            return result;
        } catch (Throwable exception) {
            logger.error(
                    "{} | Params: {{{}}} | Exception: {}",
                    formatExecution("ERROR", operation, startTime),
                    params,
                    exception.getClass().getSimpleName()
            );

            throw exception;
        }
    }

    private String formatExecution(
            String level,
            String operation,
            long startTime
    ) {
        var timestamp = OffsetDateTime.now().format(TIMESTAMP_FORMAT);
        var duration = TimeUnit.NANOSECONDS.toMillis(
                System.nanoTime() - startTime
        );

        return "[%s] [%s] [traceId=%s | spanId=%s] %s | Duration: %dms"
                .formatted(
                        timestamp,
                        level,
                        LoggingContext.get(TRACE_ID),
                        LoggingContext.get(SPAN_ID),
                        operation,
                        duration
                );
    }

    private String formatParameters(
            MethodSignature signature,
            Object[] arguments
    ) {
        var names = signature.getParameterNames();
        var parameters = new StringJoiner(", ");

        for (int index = 0; index < arguments.length; index++) {
            if (names == null || index >= names.length) {
                parameters.add("[OMITTED]");
                continue;
            }

            parameters.add(
                    formatter.format(names[index], arguments[index])
            );
        }

        return parameters.toString();
    }
}
