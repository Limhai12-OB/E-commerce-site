package app.commerce.catalog.internal;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import app.commerce.catalog.CatalogCodes;
import app.commerce.shared.ProblemException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;

import software.amazon.awssdk.core.ResponseBytes;
import software.amazon.awssdk.core.exception.SdkException;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectResponse;
import software.amazon.awssdk.services.s3.model.ListObjectsV2Request;
import software.amazon.awssdk.services.s3.model.NoSuchKeyException;
import software.amazon.awssdk.services.s3.model.S3Exception;
import software.amazon.awssdk.services.s3.model.S3Object;

/**
 * Amazon S3 (or S3-compatible) adapter of {@link MediaStorage} (AWS-01, INTEGRATION_DESIGN.md Section 5).
 *
 * <ul>
 * <li>Object key: {@code keyPrefix + key}, where {@code key} is the server-generated {@link MediaStorage#KEY}
 * ({@code products/{product id}/{random id}.{ext}}). No user-supplied name reaches a key; the database stores the key
 * without the prefix, never a URL.</li>
 * <li>The bucket stays private: objects are written without ACLs, and images are served by the application
 * (published images only), so no presigned or public URL exists.</li>
 * <li>S3 and PostgreSQL share no transaction. Uploads write the object before the row and delete it on rollback;
 * deletions happen after commit; anything left over is removed by the orphan clean-up after its grace period, which
 * never touches a key that a row refers to (MediaService).</li>
 * <li>Failures of the store (timeouts, access denied, unavailability) answer 503 {@code STORAGE_UNAVAILABLE}; logs carry
 * the error category and HTTP status only, never credentials or request signatures.</li>
 * </ul>
 */
final class S3MediaStorage implements MediaStorage, AutoCloseable {

    private static final Logger log = LoggerFactory.getLogger(S3MediaStorage.class);

    private final S3Client client;
    private final String bucket;
    private final String prefix;

    S3MediaStorage(S3Client client, String bucket, String prefix) {
        this.client = client;
        this.bucket = bucket;
        this.prefix = prefix == null ? "" : prefix;
    }

    private String objectKey(String key) {
        return prefix + MediaStorage.requireValidKey(key);
    }

    @Override
    public void put(String key, byte[] content) {
        String objectKey = objectKey(key);
        call("put", () -> client.putObject(b -> b.bucket(bucket).key(objectKey).contentType(contentType(key))
            .contentLength((long) content.length), RequestBody.fromBytes(content)));
    }

    @Override
    public Optional<byte[]> read(String key) {
        String objectKey = objectKey(key);
        try {
            ResponseBytes<GetObjectResponse> bytes = call("read",
                    () -> client.getObjectAsBytes(b -> b.bucket(bucket).key(objectKey)));
            return Optional.of(bytes.asByteArray());
        } catch (Missing e) {
            return Optional.empty();
        }
    }

    /** Whether the object exists (HEAD request). */
    boolean exists(String key) {
        String objectKey = objectKey(key);
        try {
            call("head", () -> client.headObject(b -> b.bucket(bucket).key(objectKey)));
            return true;
        } catch (Missing e) {
            return false;
        }
    }

    @Override
    public void delete(String key) {
        String objectKey = objectKey(key);
        // Deleting a missing object succeeds in S3, so a repeated delete is harmless.
        call("delete", () -> client.deleteObject(b -> b.bucket(bucket).key(objectKey)));
    }

    @Override
    public List<String> keysOlderThan(Instant olderThan) {
        List<String> keys = new ArrayList<>();
        ListObjectsV2Request request = ListObjectsV2Request.builder().bucket(bucket).prefix(prefix + "products/")
            .build();
        call("list", () -> {
            for (S3Object object : client.listObjectsV2Paginator(request).contents()) {
                String key = object.key().substring(prefix.length());
                // Only keys this application writes; anything else in the bucket is never touched.
                if (MediaStorage.KEY.matcher(key).matches() && object.lastModified().isBefore(olderThan)) {
                    keys.add(key);
                }
            }
            return null;
        });
        return keys;
    }

    @Override
    public void close() {
        client.close();
    }

    static String contentType(String key) {
        return switch (key.substring(key.lastIndexOf('.') + 1)) {
            case "jpg" -> "image/jpeg";
            case "png" -> "image/png";
            case "webp" -> "image/webp";
            default -> throw new IllegalArgumentException("Unsupported media extension");
        };
    }

    /** A missing object (404), handled by the callers that expect it. */
    private static final class Missing extends RuntimeException {
        Missing() {
            super(null, null, false, false);
        }
    }

    private <T> T call(String operation, java.util.function.Supplier<T> action) {
        try {
            return action.get();
        } catch (NoSuchKeyException e) {
            throw new Missing();
        } catch (S3Exception e) {
            // A 404 other than a missing key (for example NoSuchBucket) is a configuration fault, not a missing image.
            log.warn("Media storage {} failed: S3 status {} ({})", operation, e.statusCode(),
                    e.awsErrorDetails() == null ? "unknown" : e.awsErrorDetails().errorCode());
            throw unavailable();
        } catch (SdkException e) {
            log.warn("Media storage {} failed: {}", operation, e.getClass().getSimpleName());
            throw unavailable();
        }
    }

    static ProblemException unavailable() {
        return new ProblemException(HttpStatus.SERVICE_UNAVAILABLE, CatalogCodes.STORAGE_UNAVAILABLE,
                "Image storage is temporarily unavailable. Try again later.", Map.of(ProblemException.RETRY_AFTER, 30L));
    }
}
