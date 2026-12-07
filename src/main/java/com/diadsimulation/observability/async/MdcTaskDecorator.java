package com.diadsimulation.observability.async;

import com.diadsimulation.observability.logging.LoggingContext;
import org.springframework.core.task.TaskDecorator;

import java.util.Map;

public final class MdcTaskDecorator implements TaskDecorator {

    @Override
    public Runnable decorate(Runnable runnable) {
        var capturedContext = LoggingContext.getContext();

        return () -> executeWithContext(runnable, capturedContext);
    }

    private void executeWithContext(
            Runnable runnable,
            Map<String, String> capturedContext
    ) {
        var previousContext = LoggingContext.getContext();

        try {
            LoggingContext.restore(capturedContext);

            runnable.run();
        } finally {
            LoggingContext.restore(previousContext);
        }
    }
}
