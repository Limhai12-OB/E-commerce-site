package app.commerce;

import java.net.URI;

import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.wait.strategy.Wait;

import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.http.urlconnection.UrlConnectionHttpClient;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;

/**
 * Integration tests with the S3 media adapter (AWS-01) against S3Mock, the same S3-compatible emulator image as the
 * repository's docker-compose.yml (profile storage). This verifies the adapter against the S3 API as the emulator
 * implements it; it is not a test against Amazon S3 (IAM, bucket policies, encryption and Block Public Access are
 * verified in the manual deployment phase, AWS-05).
 */
public abstract class S3IntegrationTest extends PostgresIntegrationTest {

    public static final String S3MOCK_IMAGE = "adobe/s3mock:5.2.3";
    protected static final String BUCKET = "commerce-media-test";
    protected static final String REGION = "ap-southeast-1";
    protected static final String PREFIX = "it-media/";

    @SuppressWarnings("resource")
    protected static final GenericContainer<?> S3MOCK = new GenericContainer<>(S3MOCK_IMAGE)
            .withEnv("COM_ADOBE_TESTING_S3MOCK_STORE_INITIAL_BUCKETS", BUCKET)
            .withEnv("COM_ADOBE_TESTING_S3MOCK_STORE_REGION", REGION)
            .withExposedPorts(9090)
            .waitingFor(Wait.forListeningPort());

    static {
        S3MOCK.start();
    }

    protected static URI endpoint() {
        return URI.create("http://" + S3MOCK.getHost() + ":" + S3MOCK.getMappedPort(9090));
    }

    @DynamicPropertySource
    static void storageProperties(DynamicPropertyRegistry registry) {
        registry.add("app.media.storage", () -> "s3");
        registry.add("app.media.s3.bucket", () -> BUCKET);
        registry.add("app.media.s3.region", () -> REGION);
        registry.add("app.media.s3.key-prefix", () -> PREFIX);
        registry.add("app.media.s3.endpoint", () -> endpoint().toString());
        registry.add("app.media.s3.path-style", () -> "true");
        registry.add("app.media.s3.test-credentials", () -> "true");
        registry.add("app.media.orphan-grace", () -> "0s");
    }

    /** A separate client for the tests to look into the bucket directly. */
    protected static S3Client directClient() {
        return S3Client.builder().endpointOverride(endpoint()).region(Region.of(REGION)).forcePathStyle(true)
            .httpClientBuilder(UrlConnectionHttpClient.builder())
            .credentialsProvider(StaticCredentialsProvider.create(AwsBasicCredentials.create("test", "test")))
            .build();
    }
}
