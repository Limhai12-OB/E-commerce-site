package app.commerce.catalog.internal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.net.URI;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

import app.commerce.Browser;
import app.commerce.CatalogFixture;
import app.commerce.S3IntegrationTest;
import app.commerce.StaffLogin;
import app.commerce.TestAccounts;
import app.commerce.shared.ProblemException;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.testcontainers.postgresql.PostgreSQLContainer;

import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.NoSuchKeyException;

/**
 * AWS-01: the S3 media adapter end to end against an S3-compatible emulator (S3Mock). Not Amazon S3: see
 * {@link S3IntegrationTest}.
 */
class S3MediaIT extends S3IntegrationTest {

    private static final S3Client DIRECT = directClient();

    @Autowired
    MockMvc mvc;

    @Autowired
    JdbcClient jdbc;

    @Autowired
    TestAccounts accounts;

    @Autowired
    MediaService media;

    @Autowired
    MediaStorage storage;

    Browser admin;
    CatalogFixture catalog;
    String product;

    @AfterAll
    static void close() {
        DIRECT.close();
    }

    @BeforeEach
    void setUp() throws Exception {
        admin = StaffLogin.signedIn(mvc, accounts, "ADMINISTRATOR").browser();
        catalog = new CatalogFixture(admin);
        product = catalog.product(CatalogFixture.unique("s3media"), catalog.category());
    }

    ResultActions upload(Browser by, String productId, String name, byte[] bytes) throws Exception {
        return by.perform(MockMvcRequestBuilders.multipart("/api/v1/admin/products/" + productId + "/media")
            .file(new MockMultipartFile("file", name, "image/png", bytes)));
    }

    private String keyOf(String mediaId) {
        return jdbc.sql("select storage_key from product_media where id = :id").param("id", UUID.fromString(mediaId))
            .query(String.class).single();
    }

    private static boolean inBucket(String objectKey) {
        try {
            DIRECT.headObject(b -> b.bucket(BUCKET).key(objectKey));
            return true;
        } catch (NoSuchKeyException e) {
            return false;
        }
    }

    @Test
    void theS3AdapterIsActive() {
        assertThat(storage).isInstanceOf(S3MediaStorage.class);
    }

    @Test
    void uploadsAreStoredUnderAPrefixedServerKeyWithTheirTypeAndTheDatabaseKeepsTheBareKey() throws Exception {
        String id = CatalogFixture.id(upload(admin, product, "../../evil name.png", ImageFixtures.png(40, 30))
            .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString());
        String key = keyOf(id);
        assertThat(key).isEqualTo("products/" + product + "/" + id + ".png").doesNotContain("evil");
        var head = DIRECT.headObject(b -> b.bucket(BUCKET).key(PREFIX + key));
        assertThat(head.contentType()).isEqualTo("image/png");
        assertThat(head.contentLength()).isEqualTo(ImageFixtures.png(40, 30).length);
        assertThat(((S3MediaStorage) storage).exists(key)).isTrue();

        admin.get("/api/v1/admin/media/" + id + "/content").andExpect(status().isOk())
            .andExpect(content().contentType("image/png")).andExpect(content().bytes(ImageFixtures.png(40, 30)))
            .andExpect(header().string("Cache-Control", "no-store"));
        // The API never exposes bucket, key, or URL.
        admin.get("/api/v1/admin/products/" + product).andExpect(jsonPath("$.media[0].id").value(id))
            .andExpect(jsonPath("$.media[0].storageKey").doesNotExist())
            .andExpect(content().string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString(BUCKET))));
    }

    @Test
    void duplicateUploadsGetDistinctKeysAndInvalidFilesStoreNothing() throws Exception {
        byte[] same = ImageFixtures.png(20, 20);
        String a = CatalogFixture.id(upload(admin, product, "a.png", same).andExpect(status().isCreated())
            .andReturn().getResponse().getContentAsString());
        String b = CatalogFixture.id(upload(admin, product, "a.png", same).andExpect(status().isCreated())
            .andReturn().getResponse().getContentAsString());
        assertThat(keyOf(a)).isNotEqualTo(keyOf(b));
        int before = objectCount();
        upload(admin, product, "x.png", "<svg/>".getBytes()).andExpect(status().isUnsupportedMediaType());
        assertThat(objectCount()).isEqualTo(before);
    }

    @Test
    void unauthorizedUploadsStoreNothing() throws Exception {
        int before = objectCount();
        Browser inventory = StaffLogin.signedIn(mvc, accounts, "INVENTORY_MANAGER").browser();
        upload(inventory, product, "p.png", ImageFixtures.png(8, 8)).andExpect(status().isForbidden());
        upload(Browser.dashboard(mvc), product, "p.png", ImageFixtures.png(8, 8)).andExpect(status().isUnauthorized());
        assertThat(objectCount()).isEqualTo(before);
    }

    @Test
    void publishedProductsServeTheirS3ImagesAndDraftsDoNot() throws Exception {
        CatalogFixture.Published published = catalog.published();
        mvc.perform(MockMvcRequestBuilders.get("/api/v1/internal/media/" + published.mediaId() + "/original"))
            .andExpect(status().isOk()).andExpect(content().contentType("image/png"))
            .andExpect(header().string("X-Content-Type-Options", "nosniff"));
        assertThat(inBucket(PREFIX + keyOf(published.mediaId()))).isTrue();
        String draft = catalog.image(product);
        mvc.perform(MockMvcRequestBuilders.get("/api/v1/internal/media/" + draft + "/original"))
            .andExpect(status().isNotFound());
    }

    @Test
    void deletionRemovesTheObjectAfterCommit() throws Exception {
        String id = catalog.image(product);
        String key = keyOf(id);
        assertThat(inBucket(PREFIX + key)).isTrue();
        admin.delete("/api/v1/admin/media/" + id).andExpect(status().isNoContent());
        assertThat(inBucket(PREFIX + key)).isFalse();
        // Deleting a missing object is harmless (retried deletes, orphan clean-up).
        storage.delete(key);
    }

    @Test
    void aMissingObjectAnswersNotFoundWithoutLeakingStorageDetails() throws Exception {
        CatalogFixture.Published published = catalog.published();
        DIRECT.deleteObject(b -> b.bucket(BUCKET).key(PREFIX + keyOf(published.mediaId())));
        mvc.perform(MockMvcRequestBuilders.get("/api/v1/internal/media/" + published.mediaId() + "/original"))
            .andExpect(status().isNotFound())
            .andExpect(content().string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString(BUCKET))));
        assertThat(storage.read("products/" + UUID.randomUUID() + "/" + UUID.randomUUID() + ".png")).isEmpty();
    }

    /** S3 and PostgreSQL share no transaction: a database failure after the upload deletes the stored object. */
    @Test
    void aDatabaseFailureAfterTheUploadRemovesTheObject() throws Exception {
        int before = objectCount();
        try (Connection owner = owner(); Statement sql = owner.createStatement()) {
            sql.execute("""
                    create function commerce.fail_media_insert() returns trigger language plpgsql as $$
                    begin raise exception 'injected failure'; end $$""");
            sql.execute("create trigger fail_media_insert before insert on commerce.product_media for each row "
                    + "when (new.product_id = '" + product + "') execute function commerce.fail_media_insert()");
            try {
                upload(admin, product, "p.png", ImageFixtures.png(12, 12)).andExpect(status().is5xxServerError());
            } finally {
                sql.execute("drop trigger fail_media_insert on commerce.product_media");
                sql.execute("drop function commerce.fail_media_insert()");
            }
        }
        assertThat(objectCount()).isEqualTo(before);
        assertThat(jdbc.sql("select count(*) from product_media where product_id = :p")
            .param("p", UUID.fromString(product)).query(Long.class).single()).isZero();
    }

    @Test
    void orphanCleanUpRemovesOnlyUnreferencedApplicationObjects() throws Exception {
        String kept = catalog.image(product);
        String keptKey = keyOf(kept);
        String orphanKey = "products/" + product + "/" + UUID.randomUUID() + ".png";
        put(PREFIX + orphanKey);
        String foreign = PREFIX + "products/readme.txt";
        put(foreign);
        String otherPrefix = "other-app/products/" + product + "/" + UUID.randomUUID() + ".png";
        put(otherPrefix);
        Thread.sleep(1100);

        assertThat(media.purgeOrphans()).isGreaterThanOrEqualTo(1);
        assertThat(inBucket(PREFIX + orphanKey)).isFalse();
        assertThat(inBucket(PREFIX + keptKey)).as("referenced").isTrue();
        assertThat(inBucket(foreign)).as("not an application key").isTrue();
        assertThat(inBucket(otherPrefix)).as("outside the prefix").isTrue();
    }

    @Test
    void storeFailuresAnswerServiceUnavailable() {
        String key = "products/" + UUID.randomUUID() + "/" + UUID.randomUUID() + ".png";
        try (S3MediaStorage wrongBucket = adapter(endpoint(), "no-such-bucket-here");
                S3MediaStorage unreachable = adapter(URI.create("http://127.0.0.1:1"), BUCKET)) {
            assertThatThrownBy(() -> wrongBucket.put(key, ImageFixtures.png(4, 4)))
                .isInstanceOfSatisfying(ProblemException.class,
                        e -> assertThat(e.code()).isEqualTo("STORAGE_UNAVAILABLE"));
            assertThatThrownBy(() -> wrongBucket.read(key)).isInstanceOf(ProblemException.class);
            Instant start = Instant.now();
            assertThatThrownBy(() -> unreachable.read(key)).isInstanceOfSatisfying(ProblemException.class,
                    e -> assertThat(e.status().value()).isEqualTo(503));
            assertThat(Duration.between(start, Instant.now())).isLessThan(Duration.ofSeconds(20));
        }
        assertThatThrownBy(() -> storage.put("../../etc/passwd", new byte[1]))
            .isInstanceOf(IllegalArgumentException.class);
    }

    private static S3MediaStorage adapter(URI endpoint, String bucket) {
        MediaProperties.S3 s3 = new MediaProperties.S3(bucket, REGION, PREFIX, endpoint, true, true,
                Duration.ofSeconds(1), Duration.ofSeconds(2), Duration.ofSeconds(5), 2);
        return new MediaStorageConfiguration().s3MediaStorage(new MediaProperties("s3", null,
                org.springframework.util.unit.DataSize.ofMegabytes(10), 10000, 40_000_000L, Duration.ofHours(24), s3));
    }

    private static void put(String objectKey) {
        DIRECT.putObject(b -> b.bucket(BUCKET).key(objectKey), RequestBody.fromBytes(ImageFixtures.png(4, 4)));
    }

    private static int objectCount() {
        return DIRECT.listObjectsV2Paginator(b -> b.bucket(BUCKET).prefix(PREFIX)).contents().stream()
            .mapToInt(o -> 1).sum();
    }

    private static Connection owner() throws Exception {
        return DriverManager.getConnection("jdbc:postgresql://%s:%d/%s".formatted(POSTGRES.getHost(),
                POSTGRES.getMappedPort(PostgreSQLContainer.POSTGRESQL_PORT), DATABASE), OWNER_ROLE, OWNER_PASSWORD);
    }
}
