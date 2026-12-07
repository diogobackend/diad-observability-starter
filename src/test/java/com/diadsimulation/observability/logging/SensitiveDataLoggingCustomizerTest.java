package com.diadsimulation.observability.logging;

import org.junit.jupiter.api.Test;
import org.springframework.boot.json.JsonWriter;
import org.springframework.mock.env.MockEnvironment;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class SensitiveDataLoggingCustomizerTest {

    private final MockEnvironment environment = new MockEnvironment();

    private final SensitiveDataLoggingCustomizer customizer =
            new SensitiveDataLoggingCustomizer(environment);

    @Test
    void shouldPreserveNullValue() {
        var path = mock(JsonWriter.MemberPath.class);

        Object result = ReflectionTestUtils.invokeMethod(
                customizer,
                "maskValue",
                path,
                null
        );

        assertThat(result).isNull();
    }

    @Test
    void shouldPreserveNonStringMessageValue() {
        var path = mock(JsonWriter.MemberPath.class);

        when(path.name()).thenReturn("message");

        Object result = ReflectionTestUtils.invokeMethod(
                customizer,
                "maskValue",
                path,
                123
        );

        assertThat(result).isEqualTo(123);
    }

    @Test
    void shouldDisableMaskingWhenObservabilityIsDisabled() {
        environment.setProperty("diad.observability.enabled", "false");

        Boolean result = ReflectionTestUtils.invokeMethod(
                customizer,
                "isEnabled"
        );

        assertThat(result).isFalse();
    }
}
