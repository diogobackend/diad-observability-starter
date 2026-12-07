package com.diadsimulation.observability.masking;

import java.util.Locale;
import java.util.regex.Pattern;

import static com.diadsimulation.observability.constants.SensitiveDataConstants.MASKED_VALUE;
import static com.diadsimulation.observability.constants.SensitiveDataConstants.SENSITIVE_FIELDS;

public final class SensitiveDataMasker {

    private static final Pattern FIELD_SEPARATOR_PATTERN =
            Pattern.compile("[^a-z0-9]");

    public String mask(String fieldName, String value) {
        if (value == null) {
            return null;
        }

        return isSensitive(fieldName) ? MASKED_VALUE : value;
    }

    public boolean isSensitive(String fieldName) {
        return fieldName != null
                && SENSITIVE_FIELDS.contains(normalize(fieldName));
    }

    private String normalize(String fieldName) {
        var normalized = fieldName.toLowerCase(Locale.ROOT);

        return FIELD_SEPARATOR_PATTERN.matcher(normalized).replaceAll("");
    }
}
