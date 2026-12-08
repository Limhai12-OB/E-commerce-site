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
 * @param storage        {@code filesystem} for the local adapter; empty when no storage is configured, in which case
 *                       uploads answer 503 {@code STORAGE_NOT_CONFIGURED}. The S3 adapter of the production design is
 *                       not built yet (deployment is deferred), and production refuses the file system adapter.
 * @param filesystemRoot directory of the local adapter, outside the repository
 * @param maxUploadSize  10 MB per upload (TGT-29, proposed)
 * @param maxDimension   longest side in pixels (proposed technical value against decompression bombs)
 * @param maxPixels      width times height (proposed technical value)
 * @param orphanGrace    stored objects without a database row are deleted after this time (NFR-RES-004)
 */
@Validated
@ConfigurationProperties("app.media")
record MediaProperties(String storage, Path filesystemRoot, @NotNull @DefaultValue("10MB") DataSize maxUploadSize,
        @Min(100) @Max(30000) @DefaultValue("10000") int maxDimension,
        @Min(10_000) @DefaultValue("40000000") long maxPixels, @NotNull @DefaultValue("24h") Duration orphanGrace) {

    static final String FILESYSTEM = "filesystem";
}
