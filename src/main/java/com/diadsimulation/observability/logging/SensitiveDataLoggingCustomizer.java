package com.diadsimulation.observability.logging;

import com.diadsimulation.observability.masking.SensitiveDataMasker;
import com.diadsimulation.observability.masking.SensitiveMessageMasker;
import org.springframework.boot.json.JsonWriter;
import org.springframework.boot.logging.structured.StructuredLoggingJsonMembersCustomizer;
import org.springframework.core.env.Environment;

import static com.diadsimulation.observability.constants.SensitiveDataConstants.MASKED_VALUE;

public final class SensitiveDataLoggingCustomizer
        implements StructuredLoggingJsonMembersCustomizer<Object> {

    private static final String OBSERVABILITY_ENABLED = "diad.observability.enabled";
    private static final String MASKING_ENABLED = "diad.observability.masking.enabled";
    private static final String MESSAGE_FIELD = "message";

    private final Environment environment;
    private final SensitiveDataMasker masker = new SensitiveDataMasker();
    private final SensitiveMessageMasker messageMasker = new SensitiveMessageMasker();

    public SensitiveDataLoggingCustomizer(Environment environment) {
        this.environment = environment;
    }

    @Override
    public void customize(JsonWriter.Members<Object> members) {
        if (!isEnabled()) {
            return;
        }

        members.applyingValueProcessor(this::maskValue);
    }

    private Object maskValue(JsonWriter.MemberPath path, Object value) {
        if (value == null) {
            return null;
        }

        if (masker.isSensitive(path.name())) {
            return MASKED_VALUE;
        }

        if (MESSAGE_FIELD.equals(path.name()) && value instanceof String message) {
            return messageMasker.mask(message);
        }

        return value;
    }

    private boolean isEnabled() {
        return environment.getProperty(OBSERVABILITY_ENABLED, Boolean.class, true)
                && environment.getProperty(MASKING_ENABLED, Boolean.class, true);
    }
}
