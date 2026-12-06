package com.diadsimulation.observability.logging;

import org.slf4j.MDC;
import java.util.Map;

public final class LoggingContext {

    private LoggingContext() {
    }

    public static void put(String key, String value) {
        MDC.put(key, value);
    }

    public static String get(String key) {
        return MDC.get(key);
    }

    public static void remove(String key) {
        MDC.remove(key);
    }

    public static Map<String, String> getContext() {
        var context = MDC.getCopyOfContextMap();

        return context == null ? Map.of() : Map.copyOf(context);
    }

    public static void restore(Map<String, String> context) {
        if (context == null || context.isEmpty()) {
            MDC.clear();
            return;
        }

        MDC.setContextMap(context);
    }

    public static void clear() {
        MDC.clear();
    }
}
