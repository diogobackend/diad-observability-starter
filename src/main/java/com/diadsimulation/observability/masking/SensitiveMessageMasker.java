package com.diadsimulation.observability.masking;

import java.util.regex.Pattern;

import static com.diadsimulation.observability.constants.SensitiveDataConstants.MASKED_VALUE;

public final class SensitiveMessageMasker {

    private static final Pattern BEARER_PATTERN =
            Pattern.compile("(?i)(\\bBearer\\s+)[a-z0-9._~+/=-]+");

    private static final Pattern CPF_PATTERN =
            Pattern.compile("(?<!\\d)\\d{3}\\.?\\d{3}\\.?\\d{3}-?\\d{2}(?!\\d)");

    private static final Pattern PASSWORD_PATTERN =
            Pattern.compile("(?i)(\\b(?:password|senha)\\s*[:=]\\s*)"
                    + "(\"[^\"]*\"|'[^']*'|\\[REDACTED\\]|[^\\s,;]+)");

    public String mask(String message) {
        if (message == null || message.isBlank()) {
            return message;
        }

        var maskedMessage = maskBearerToken(message);
        maskedMessage = maskCpf(maskedMessage);

        return maskPassword(maskedMessage);
    }

    private String maskBearerToken(String message) {
        return BEARER_PATTERN.matcher(message)
                .replaceAll("$1" + MASKED_VALUE);
    }

    private String maskCpf(String message) {
        return CPF_PATTERN.matcher(message)
                .replaceAll(MASKED_VALUE);
    }

    private String maskPassword(String message) {
        return PASSWORD_PATTERN.matcher(message)
                .replaceAll("$1" + MASKED_VALUE);
    }
}
