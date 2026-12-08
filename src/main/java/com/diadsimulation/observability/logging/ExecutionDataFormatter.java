package com.diadsimulation.observability.logging;

import com.diadsimulation.observability.masking.SensitiveDataMasker;
import com.diadsimulation.observability.masking.SensitiveMessageMasker;

import java.lang.reflect.Modifier;
import java.util.StringJoiner;

import static com.diadsimulation.observability.constants.SensitiveDataConstants.MASKED_VALUE;

public final class ExecutionDataFormatter {

    private final SensitiveDataMasker dataMasker = new SensitiveDataMasker();
    private final SensitiveMessageMasker messageMasker = new SensitiveMessageMasker();

    public String format(String name, Object value) {
        if (value == null) {
            return "null";
        }

        if (dataMasker.isSensitive(name)) {
            return MASKED_VALUE;
        }

        if (value instanceof Number || value instanceof Boolean
                || value instanceof Enum<?>) {
            return String.valueOf(value);
        }

        if (value instanceof CharSequence text) {
            return "\"" + messageMasker.mask(text.toString())
                    .replace("\\", "\\\\")
                    .replace("\"", "\\\"")
                    .replace("\r", "\\r")
                    .replace("\n", "\\n") + "\"";
        }

        return formatObject(value);
    }

    private String formatObject(Object value) {
        var type = value.getClass();

        if (type.getPackageName().startsWith("java.")
                || type.isArray()) {
            return "[OMITTED]";
        }

        var fields = new StringJoiner(
                ", ",
                type.getSimpleName() + " {",
                "}"
        );

        for (var field : type.getDeclaredFields()) {
            if (Modifier.isStatic(field.getModifiers())
                    || field.isSynthetic()) {
                continue;
            }

            try {
                if (!field.trySetAccessible()) {
                    continue;
                }

                var fieldName = field.getName();
                var fieldValue = field.get(value);

                var formatted = dataMasker.isSensitive(fieldName)
                        ? MASKED_VALUE
                        : formatField(fieldName, fieldValue);

                fields.add(fieldName + ": " + formatted);
            } catch (IllegalAccessException | RuntimeException exception) {
                fields.add(field.getName() + ": [OMITTED]");
            }
        }

        return fields.toString();
    }

    private String formatField(String name, Object value) {
        if (value == null
                || value instanceof Number
                || value instanceof Boolean
                || value instanceof CharSequence
                || value instanceof Enum<?>) {
            return format(name, value);
        }

        return "[OMITTED]";
    }
}
