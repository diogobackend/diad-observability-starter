package com.diadsimulation.observability.logging;

import com.diadsimulation.observability.filter.CorrelationIdFilter;
import com.diadsimulation.observability.filter.HttpRequestLoggingFilter;
import com.diadsimulation.observability.tracing.CorrelationIdGenerator;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.context.annotation.Configuration;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(OutputCaptureExtension.class)
class HttpRequestLoggingIntegrationTest {

    private static final String CORRELATION_HEADER = "X-Correlation-ID";
    private static final String CORRELATION_VALUE = "correlation-123";
    private static final String REQUEST_METHOD = "GET";
    private static final String REQUEST_PATH = "/api/candidates";
    private static final String REQUEST_COMPLETED = "HTTP request completed";
    private static final int RESPONSE_STATUS = 200;

    private static final String STRUCTURED_ENABLED =
            "diad.observability.logging.structured=true";

    private final CorrelationIdFilter correlationFilter =
            new CorrelationIdFilter(new CorrelationIdGenerator(), CORRELATION_HEADER);

    private final HttpRequestLoggingFilter loggingFilter =
            new HttpRequestLoggingFilter();

    @AfterEach
    void tearDown() {
        LoggingContext.clear();
    }

    @Test
    void shouldGenerateStructuredHttpRequestLog(CapturedOutput output) throws Exception {
        try (var context = new SpringApplicationBuilder(TestConfiguration.class)
                .web(WebApplicationType.NONE)
                .properties(STRUCTURED_ENABLED)
                .run()) {

            var request = new MockHttpServletRequest(REQUEST_METHOD, REQUEST_PATH);
            var response = new MockHttpServletResponse();

            request.addHeader(CORRELATION_HEADER, CORRELATION_VALUE);

            correlationFilter.doFilter(request, response, this::executeLoggingFilter);

            assertThat(output.getOut())
                    .contains(jsonField("message", REQUEST_COMPLETED))
                    .contains(jsonField("correlationId", CORRELATION_VALUE))
                    .contains(jsonField("httpMethod", REQUEST_METHOD))
                    .contains(jsonField("httpPath", REQUEST_PATH))
                    .contains(jsonField("httpStatus", String.valueOf(RESPONSE_STATUS)))
                    .containsPattern("\"durationMs\":\"\\d+\"");

            assertThat(response.getHeader(CORRELATION_HEADER))
                    .isEqualTo(CORRELATION_VALUE);

            assertThat(LoggingContext.getContext()).isEmpty();
        }
    }

    private void executeLoggingFilter(
            jakarta.servlet.ServletRequest request,
            jakarta.servlet.ServletResponse response
    ) throws jakarta.servlet.ServletException, java.io.IOException {
        loggingFilter.doFilter(request, response, this::completeRequest);
    }

    private void completeRequest(
            jakarta.servlet.ServletRequest request,
            jakarta.servlet.ServletResponse response
    ) {
        var httpResponse = (jakarta.servlet.http.HttpServletResponse) response;

        httpResponse.setStatus(RESPONSE_STATUS);
    }

    private String jsonField(String field, String value) {
        return "\"" + field + "\":\"" + value + "\"";
    }

    @Configuration(proxyBeanMethods = false)
    static class TestConfiguration {
    }
}
