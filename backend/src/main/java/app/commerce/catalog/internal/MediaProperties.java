package app.commerce.catalog.internal;

import java.nio.file.Path;
import java.time.Duration;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.util.unit.DataSize;
import org.springframework.validation.annotation.Validated;

/**
 * Product image storage and upload limits (SECURITY_ARCHITECTURE.md Section 10, INTEGRATION_DESIGN.md Section 5).
 *
 * @param storage        {@code filesystem} for the local adapter (refused in production), {@code s3} for Amazon S3 or an
 *                       S3-compatible store (AWS-01); empty when no storage is configured, in which case uploads answer
 *                       503 {@code STORAGE_NOT_CONFIGURED}
 * @param filesystemRoot directory of the local adapter, outside the repository
 * @param maxUploadSize  10 MB per upload (TGT-29, proposed)
 * @param maxDimension   longest side in pixels (proposed technical value against decompression bombs)
 * @param maxPixels      width times height (proposed technical value)
 * @param orphanGrace    stored objects without a database row are deleted after this time (NFR-RES-004)
 * @param s3             settings of the S3 adapter, read only when {@code storage} is {@code s3}
 */
@Validated
@ConfigurationProperties("app.media")
record MediaProperties(String storage, Path filesystemRoot, @NotNull @DefaultValue("10MB") DataSize maxUploadSize,
        @Min(100) @Max(30000) @DefaultValue("10000") int maxDimension,
        @Min(10_000) @DefaultValue("40000000") long maxPixels, @NotNull @DefaultValue("24h") Duration orphanGrace,
        @DefaultValue S3 s3) {

    static final String FILESYSTEM = "filesystem";
    static final String S3_STORAGE = "s3";

    /**
     * S3 adapter settings (AWS-01). Credentials are never configured here: the AWS default provider chain supplies them
     * (on EC2, the instance profile). {@code testCredentials} exists only for a local S3-compatible emulator reached
     * through {@code endpoint}; production refuses both a plain-HTTP endpoint and test credentials.
     *
     * @param bucket          bucket name (required)
     * @param region          AWS region, for example {@code ap-southeast-1} (required)
     * @param keyPrefix       optional prefix in front of every object key, for example {@code prod/}; the database keeps
     *                        the key without the prefix, so the prefix can change with a copy of the objects
     * @param endpoint        optional endpoint override (an emulator in tests and local development)
     * @param pathStyle       path-style addressing, needed by most emulators
     * @param testCredentials fixed dummy credentials for an emulator; never in production
     * @param connectTimeout  TCP connect timeout
     * @param requestTimeout  timeout of one HTTP attempt
     * @param callTimeout     timeout of a whole call including retries
     * @param maxAttempts     attempts per call, including the first (retries use the SDK's standard backoff)
     */
    record S3(String bucket, String region, @DefaultValue("") String keyPrefix, java.net.URI endpoint,
            @DefaultValue("false") boolean pathStyle, @DefaultValue("false") boolean testCredentials,
            @DefaultValue("3s") Duration connectTimeout, @DefaultValue("20s") Duration requestTimeout,
            @DefaultValue("45s") Duration callTimeout, @Min(1) @Max(10) @DefaultValue("3") int maxAttempts) {
    }
}
