package com.diadsimulation.observability.logging;

import ch.qos.logback.classic.pattern.MessageConverter;
import ch.qos.logback.classic.spi.ILoggingEvent;
import com.diadsimulation.observability.masking.SensitiveMessageMasker;

public final class SensitiveMessageConverter extends MessageConverter {

    private final SensitiveMessageMasker masker =
            new SensitiveMessageMasker();

    @Override
    public String convert(ILoggingEvent event) {
        return masker.mask(super.convert(event));
    }
}

