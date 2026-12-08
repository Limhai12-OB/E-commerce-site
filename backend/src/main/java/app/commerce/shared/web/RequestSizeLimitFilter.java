package app.commerce.shared.web;

import java.io.IOException;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ReadListener;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletInputStream;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Request body size limit (Task 14 brief Section 19): JSON bodies of this API are small, so anything over the limit
 * (1 MiB by default) is refused with 413 before it is read. A declared length over the limit is refused at once; a body
 * without a declared length is cut off when it passes the limit. File uploads, which arrive with the catalog, will
 * have their own limit: a multipart POST to the product image upload (EP-MED-01) may carry up to
 * {@code app.web.max-upload-request-bytes} (an image of at most 10 MB, TGT-29, plus multipart overhead); the servlet
 * multipart limits and the media service check the image itself.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 10)
class RequestSizeLimitFilter extends OncePerRequestFilter {

    private static final java.util.regex.Pattern UPLOAD_PATH = java.util.regex.Pattern.compile(
            "/api/v1/admin/products/[0-9a-fA-F-]{36}/media");

    private final long maxBytes;
    private final long maxUploadBytes;

    RequestSizeLimitFilter(@Value("${app.web.max-request-bytes:1048576}") long maxBytes,
            @Value("${app.web.max-upload-request-bytes:11534336}") long maxUploadBytes) {
        this.maxBytes = maxBytes;
        this.maxUploadBytes = maxUploadBytes;
    }

    long limitFor(HttpServletRequest request) {
        String type = request.getContentType();
        boolean upload = "POST".equals(request.getMethod()) && type != null
                && type.toLowerCase(java.util.Locale.ROOT).startsWith("multipart/form-data")
                && UPLOAD_PATH.matcher(request.getRequestURI()).matches();
        return upload ? maxUploadBytes : maxBytes;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        long limit = limitFor(request);
        if (request.getContentLengthLong() > limit) {
            response.sendError(HttpServletResponse.SC_REQUEST_ENTITY_TOO_LARGE);
            return;
        }
        chain.doFilter(new LimitedRequest(request, limit), response);
    }

    private static final class LimitedRequest extends HttpServletRequestWrapper {

        private final long maxBytes;
        private ServletInputStream stream;

        LimitedRequest(HttpServletRequest request, long maxBytes) {
            super(request);
            this.maxBytes = maxBytes;
        }

        @Override
        public ServletInputStream getInputStream() throws IOException {
            if (stream == null) {
                ServletInputStream delegate = super.getInputStream();
                stream = new ServletInputStream() {
                    private long read;

                    @Override
                    public int read() throws IOException {
                        int b = delegate.read();
                        if (b >= 0 && ++read > maxBytes) {
                            throw new IOException("Request body exceeds " + maxBytes + " bytes");
                        }
                        return b;
                    }

                    @Override
                    public int read(byte[] buffer, int offset, int length) throws IOException {
                        int n = delegate.read(buffer, offset, length);
                        if (n > 0) {
                            read += n;
                            if (read > maxBytes) {
                                throw new IOException("Request body exceeds " + maxBytes + " bytes");
                            }
                        }
                        return n;
                    }

                    @Override
                    public boolean isFinished() {
                        return delegate.isFinished();
                    }

                    @Override
                    public boolean isReady() {
                        return delegate.isReady();
                    }

                    @Override
                    public void setReadListener(ReadListener listener) {
                        delegate.setReadListener(listener);
                    }
                };
            }
            return stream;
        }
    }
}
