package com.diadsimulation.observability.constants;

import java.util.Set;

public final class SensitiveDataConstants {

    public static final String MASKED_VALUE = "[REDACTED]";

    public static final Set<String> SENSITIVE_FIELDS = Set.of(
            "password",
            "senha",
            "cpf",
            "rg",
            "authorization",
            "token",
            "accesstoken",
            "refreshtoken",
            "apikey",
            "clientsecret",
            "secret",
            "credential",
            "credentials",
            "cookie",
            "setcookie"
    );

    private SensitiveDataConstants() {
    }
}
