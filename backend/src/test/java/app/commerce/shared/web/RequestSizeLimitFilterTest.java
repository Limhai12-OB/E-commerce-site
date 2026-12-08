package app.commerce.shared.web;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;

/** Only multipart image uploads to EP-MED-01 get the larger body limit; everything else keeps 1 MiB. */
class RequestSizeLimitFilterTest {

    private final RequestSizeLimitFilter filter = new RequestSizeLimitFilter(1_048_576, 11_534_336);

    private static MockHttpServletRequest request(String method, String uri, String contentType) {
        MockHttpServletRequest request = new MockHttpServletRequest(method, uri);
        request.setContentType(contentType);
        return request;
    }

    @Test
    void imageUploadsGetTheUploadLimit() {
        String upload = "/api/v1/admin/products/" + UUID.randomUUID() + "/media";
        assertThat(filter.limitFor(request("POST", upload, "multipart/form-data; boundary=x"))).isEqualTo(11_534_336);
    }

    @Test
    void everythingElseKeepsTheJsonLimit() {
        String upload = "/api/v1/admin/products/" + UUID.randomUUID() + "/media";
        assertThat(filter.limitFor(request("POST", upload, "application/json"))).isEqualTo(1_048_576);
        assertThat(filter.limitFor(request("PUT", upload, "multipart/form-data"))).isEqualTo(1_048_576);
        assertThat(filter.limitFor(request("POST", "/api/v1/admin/products", "multipart/form-data")))
            .isEqualTo(1_048_576);
        assertThat(filter.limitFor(request("POST", upload + "/../../staff", "multipart/form-data")))
            .isEqualTo(1_048_576);
        assertThat(filter.limitFor(request("POST", "/api/v1/store/auth/recovery-requests", "multipart/form-data")))
            .isEqualTo(1_048_576);
    }
}
