package app.commerce.shared.web;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.concurrent.atomic.AtomicReference;

import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

class CorrelationIdFilterTest {

    private final CorrelationIdFilter filter = new CorrelationIdFilter();

    @Test
    void keepsWellFormedIncomingIdentifier() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/v1/public/products");
        request.addHeader("X-Request-Id", "01JF3M8Z6Q4V7W2K9T5R8YB3NC");
        MockHttpServletResponse response = new MockHttpServletResponse();
        AtomicReference<String> seenInMdc = new AtomicReference<>();

        filter.doFilter(request, response, new MockFilterChain() {
            @Override
            public void doFilter(jakarta.servlet.ServletRequest req, jakarta.servlet.ServletResponse res) {
                seenInMdc.set(MDC.get(CorrelationIdFilter.MDC_KEY));
            }
        });

        assertThat(response.getHeader("X-Request-Id")).isEqualTo("01JF3M8Z6Q4V7W2K9T5R8YB3NC");
        assertThat(seenInMdc.get()).isEqualTo("01JF3M8Z6Q4V7W2K9T5R8YB3NC");
        assertThat(MDC.get(CorrelationIdFilter.MDC_KEY)).as("cleared after the request").isNull();
    }

    @Test
    void replacesMissingOrUnsafeIdentifiers() {
        for (String incoming : new String[] {null, "", "short", "has space inside", "line\r\nbreak-injection",
            "x".repeat(65), "<script>alert(1)</script>"}) {
            String id = CorrelationIdFilter.acceptOrGenerate(incoming);
            assertThat(id).isNotEqualTo(incoming).matches("[0-9a-f-]{36}");
        }
    }
}
