package app.commerce.catalog.internal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;

import app.commerce.shared.ProblemException;

import org.junit.jupiter.api.Test;

/** SECURITY_ARCHITECTURE.md Section 10: content-based type detection, size limits before decoding, full decode. */
class ImageInspectorTest {

    private final ImageInspector inspector = new ImageInspector(4000, 4_000_000L);

    @Test
    void acceptsRealImagesByTheirContent() {
        var png = inspector.inspect(ImageFixtures.png(40, 30));
        assertThat(png.contentType()).isEqualTo("image/png");
        assertThat(png.extension()).isEqualTo("png");
        assertThat(png.width()).isEqualTo(40);
        assertThat(png.height()).isEqualTo(30);
        assertThat(inspector.inspect(ImageFixtures.jpeg(20, 20)).contentType()).isEqualTo("image/jpeg");
    }

    @Test
    void refusesFilesThatAreNotSupportedImages() {
        assertRefused("<svg xmlns='http://www.w3.org/2000/svg'><script>alert(1)</script></svg>"
            .getBytes(StandardCharsets.UTF_8), "UNSUPPORTED_IMAGE");
        assertRefused("<html><script>alert(1)</script></html>".getBytes(StandardCharsets.UTF_8), "UNSUPPORTED_IMAGE");
        assertRefused("GIF89a......".getBytes(StandardCharsets.US_ASCII), "UNSUPPORTED_IMAGE");
        assertRefused(new byte[0], "UNSUPPORTED_IMAGE");
    }

    @Test
    void refusesFilesWithAnImageSignatureThatDoNotDecode() {
        byte[] png = ImageFixtures.png(40, 30);
        // A PNG header followed by HTML: a polyglot that only pretends to be an image.
        byte[] fake = Arrays.copyOf(png, 40);
        byte[] html = "<html><script>alert(1)</script></html>".getBytes(StandardCharsets.UTF_8);
        byte[] polyglot = new byte[fake.length + html.length];
        System.arraycopy(fake, 0, polyglot, 0, fake.length);
        System.arraycopy(html, 0, polyglot, fake.length, html.length);
        assertRefused(polyglot, "UNSUPPORTED_IMAGE");
        byte[] truncatedJpeg = Arrays.copyOf(ImageFixtures.jpeg(64, 64), 30);
        assertRefused(truncatedJpeg, "UNSUPPORTED_IMAGE");
        assertRefused("RIFF\0\0\0\0WEBPVP8 garbage".getBytes(StandardCharsets.ISO_8859_1), "UNSUPPORTED_IMAGE");
    }

    @Test
    void refusesImagesLargerThanTheLimitsBeforeDecoding() {
        ImageInspector small = new ImageInspector(100, 5_000L);
        assertThatThrownBy(() -> small.inspect(ImageFixtures.png(101, 10))).isInstanceOf(ProblemException.class)
            .satisfies(e -> assertThat(((ProblemException) e).code()).isEqualTo("IMAGE_TOO_LARGE"));
        assertThatThrownBy(() -> small.inspect(ImageFixtures.png(90, 90))).isInstanceOf(ProblemException.class)
            .satisfies(e -> assertThat(((ProblemException) e).code()).isEqualTo("IMAGE_TOO_LARGE"));
    }

    private void assertRefused(byte[] data, String code) {
        assertThatThrownBy(() -> inspector.inspect(data)).isInstanceOf(ProblemException.class)
            .satisfies(e -> assertThat(((ProblemException) e).code()).isEqualTo(code));
    }
}
