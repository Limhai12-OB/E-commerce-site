package app.commerce.catalog.internal;

import java.util.regex.Pattern;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.AwsCredentialsProvider;
import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.awscore.retry.AwsRetryStrategy;
import software.amazon.awssdk.core.client.config.ClientOverrideConfiguration;
import software.amazon.awssdk.http.urlconnection.UrlConnectionHttpClient;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3Configuration;

/**
 * Chooses the media storage adapter from {@code app.media.storage}: {@code filesystem} (local development and tests),
 * {@code s3} (Amazon S3 or an S3-compatible emulator, AWS-01); none is registered when it is empty. An unknown value
 * stops startup in production (ProductionSafetyCheck).
 */
@Configuration(proxyBeanMethods = false)
class MediaStorageConfiguration {

    /** Empty, or lower-case segments ending in a slash, for example {@code prod/} or {@code shop/media/}. */
    static final Pattern KEY_PREFIX = Pattern.compile("([a-z0-9][a-z0-9-]{0,62}/){0,4}");
    /** S3 bucket naming rules (general purpose buckets), without the rarely used dots. */
    static final Pattern BUCKET = Pattern.compile("[a-z0-9][a-z0-9-]{1,61}[a-z0-9]");
    static final Pattern REGION = Pattern.compile("[a-z]{2}(-[a-z]+)+-\\d");

    @Bean
    @ConditionalOnProperty(name = "app.media.storage", havingValue = MediaProperties.FILESYSTEM)
    MediaStorage fileSystemMediaStorage(MediaProperties properties) {
        if (properties.filesystemRoot() == null) {
            throw new IllegalStateException("app.media.filesystem-root is required for the file system adapter");
        }
        return new FileSystemMediaStorage(properties.filesystemRoot());
    }

    @Bean(destroyMethod = "close")
    @ConditionalOnProperty(name = "app.media.storage", havingValue = MediaProperties.S3_STORAGE)
    S3MediaStorage s3MediaStorage(MediaProperties properties) {
        MediaProperties.S3 s3 = validate(properties.s3());
        AwsCredentialsProvider credentials = s3.testCredentials()
                // Emulator only (refused in production): fixed dummy values, never real keys.
                ? StaticCredentialsProvider.create(AwsBasicCredentials.create("test-access-key", "test-secret-key"))
                // Environment, profile, web identity, ECS, or the EC2 instance profile (IMDSv2): no keys in config.
                : DefaultCredentialsProvider.builder().build();
        var builder = S3Client.builder().region(Region.of(s3.region())).credentialsProvider(credentials)
            .httpClientBuilder(UrlConnectionHttpClient.builder().connectionTimeout(s3.connectTimeout())
                .socketTimeout(s3.requestTimeout()))
            .overrideConfiguration(ClientOverrideConfiguration.builder().apiCallAttemptTimeout(s3.requestTimeout())
                .apiCallTimeout(s3.callTimeout())
                .retryStrategy(AwsRetryStrategy.standardRetryStrategy().toBuilder().maxAttempts(s3.maxAttempts())
                    .build())
                .build())
            .serviceConfiguration(S3Configuration.builder().pathStyleAccessEnabled(s3.pathStyle()).build());
        if (s3.endpoint() != null) {
            builder.endpointOverride(s3.endpoint());
        }
        return new S3MediaStorage(builder.build(), s3.bucket(), s3.keyPrefix());
    }

    /** Refuses a missing or malformed bucket, region, or key prefix at startup, in every profile. */
    static MediaProperties.S3 validate(MediaProperties.S3 s3) {
        if (s3 == null || s3.bucket() == null || !BUCKET.matcher(s3.bucket()).matches()) {
            throw new IllegalStateException("app.media.s3.bucket is missing or not a valid bucket name");
        }
        if (s3.region() == null || !REGION.matcher(s3.region()).matches()) {
            throw new IllegalStateException("app.media.s3.region is missing or not a valid AWS region");
        }
        if (!KEY_PREFIX.matcher(s3.keyPrefix()).matches()) {
            throw new IllegalStateException(
                    "app.media.s3.key-prefix must be empty or lower-case segments each ending in '/'");
        }
        if (s3.endpoint() != null && (s3.endpoint().getScheme() == null || s3.endpoint().getHost() == null)) {
            throw new IllegalStateException("app.media.s3.endpoint must be an absolute http(s) URL");
        }
        return s3;
    }
}
