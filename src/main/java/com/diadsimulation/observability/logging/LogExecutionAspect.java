package com.diadsimulation.observability.logging;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.LoggerFactory;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.StringJoiner;
import java.util.concurrent.TimeUnit;

import static com.diadsimulation.observability.constants.LoggingConstants.SPAN_ID;
import static com.diadsimulation.observability.constants.LoggingConstants.TRACE_ID;

@Aspect
public class LogExecutionAspect {

    private static final DateTimeFormatter TIMESTAMP_FORMAT =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss.SSS");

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

        Object result;

        try {
            result = joinPoint.proceed();
        } catch (Throwable exception) {
            logger.error(
                    "{} | Params: {} | Exception: {}",
                    formatExecution("ERROR", operation, startTime),
                    params,
                    exception.getClass().getSimpleName()
            );

            throw exception;
        }

        var execution = formatExecution("INFO", operation, startTime);

        logger.info(
                "{} | Params: {} | Result: {}",
                execution,
                params,
                formatter.format("result", result)
        );

        return result;
    }

    private String formatExecution(
            String level,
            String operation,
            long startTime
    ) {
        var duration = TimeUnit.NANOSECONDS.toMillis(
                System.nanoTime() - startTime
        );

        var timestamp = LocalDateTime.now().format(TIMESTAMP_FORMAT);

        return "[%s] [%s] [traceId=%s | spanId=%s] %s | Duration: %dms"
                .formatted(
                        level,
                        timestamp,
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
        var parameters = new StringJoiner(", ", "{", "}");

        for (int index = 0; index < arguments.length; index++) {
            if (names == null || index >= names.length) {
                parameters.add("[OMITTED]");
                continue;
            }

            var name = names[index];

            parameters.add(
                    name + ": " + formatter.format(name, arguments[index])
            );
        }

        return parameters.toString();
    }
}
