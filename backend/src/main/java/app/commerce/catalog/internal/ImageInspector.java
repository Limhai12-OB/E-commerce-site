package app.commerce.catalog.internal;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.Arrays;
import java.util.Iterator;

import javax.imageio.ImageIO;
import javax.imageio.ImageReadParam;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;

import app.commerce.catalog.CatalogCodes;
import app.commerce.shared.ProblemException;

import org.springframework.http.HttpStatus;

/**
 * Upload content check (SECURITY_ARCHITECTURE.md Section 10, NFR-SEC-021): the type is taken from the file's own
 * bytes, never from its name or declared type; only JPEG, PNG, and WebP are accepted; the dimensions are read from the
 * header and limited before any pixel is decoded (decompression bombs); then the whole image is decoded, with
 * subsampling so that memory stays bounded, and anything that fails to decode is refused.
 */
final class ImageInspector {

    /** Decoding target: the stream is read completely, but at most about this many pixels are kept in memory. */
    private static final long DECODE_PIXELS = 4_000_000L;

    private final int maxDimension;
    private final long maxPixels;

    ImageInspector(int maxDimension, long maxPixels) {
        this.maxDimension = maxDimension;
        this.maxPixels = maxPixels;
    }

    record Inspected(String contentType, String extension, int width, int height) {
    }

    enum Format {
        JPEG("image/jpeg", "jpg", "jpeg"),
        PNG("image/png", "png", "png"),
        WEBP("image/webp", "webp", "webp");

        final String contentType;
        final String extension;
        final String readerName;

        Format(String contentType, String extension, String readerName) {
            this.contentType = contentType;
            this.extension = extension;
            this.readerName = readerName;
        }
    }

    static {
        // No temporary files while decoding.
        ImageIO.setUseCache(false);
    }

    static Format sniff(byte[] data) {
        if (data.length >= 3 && (data[0] & 0xFF) == 0xFF && (data[1] & 0xFF) == 0xD8 && (data[2] & 0xFF) == 0xFF) {
            return Format.JPEG;
        }
        byte[] png = {(byte) 0x89, 'P', 'N', 'G', '\r', '\n', 0x1A, '\n'};
        if (data.length >= 8 && Arrays.equals(Arrays.copyOf(data, 8), png)) {
            return Format.PNG;
        }
        if (data.length >= 12 && data[0] == 'R' && data[1] == 'I' && data[2] == 'F' && data[3] == 'F'
                && data[8] == 'W' && data[9] == 'E' && data[10] == 'B' && data[11] == 'P') {
            return Format.WEBP;
        }
        return null;
    }

    Inspected inspect(byte[] data) {
        Format format = sniff(data);
        if (format == null) {
            throw unsupported("Only JPEG, PNG, and WebP images are accepted.");
        }
        Iterator<ImageReader> readers = ImageIO.getImageReadersByFormatName(format.readerName);
        if (!readers.hasNext()) {
            throw new IllegalStateException("No image reader for " + format);
        }
        ImageReader reader = readers.next();
        try (ImageInputStream input = ImageIO.createImageInputStream(new ByteArrayInputStream(data))) {
            reader.setInput(input, true, true);
            int width = reader.getWidth(0);
            int height = reader.getHeight(0);
            if (width <= 0 || height <= 0) {
                throw unsupported("The image has no pixels.");
            }
            if (width > maxDimension || height > maxDimension || (long) width * height > maxPixels) {
                throw new ProblemException(HttpStatus.UNPROCESSABLE_CONTENT, CatalogCodes.IMAGE_TOO_LARGE,
                        "The image is larger than " + maxDimension + " pixels on a side or " + maxPixels
                                + " pixels in total.");
            }
            ImageReadParam param = reader.getDefaultReadParam();
            int step = (int) Math.max(1, Math.ceil(Math.sqrt((double) width * height / DECODE_PIXELS)));
            param.setSourceSubsampling(step, step, 0, 0);
            BufferedImage image = reader.read(0, param);
            if (image == null) {
                throw unsupported("The image could not be decoded.");
            }
            return new Inspected(format.contentType, format.extension, width, height);
        } catch (ProblemException e) {
            throw e;
        } catch (IOException | RuntimeException e) {
            throw unsupported("The file is not a valid " + format.name() + " image.");
        } finally {
            reader.dispose();
        }
    }

    private static ProblemException unsupported(String detail) {
        return new ProblemException(HttpStatus.UNSUPPORTED_MEDIA_TYPE, CatalogCodes.UNSUPPORTED_IMAGE, detail);
    }
}
