package app.commerce.catalog.internal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

import app.commerce.Browser;
import app.commerce.CatalogFixture;
import app.commerce.PostgresIntegrationTest;
import app.commerce.StaffLogin;
import app.commerce.TestAccounts;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

/** Product image upload security (SECURITY_ARCHITECTURE.md Section 10, NFR-SEC-021, AC-SEC-020). */
class MediaIT extends PostgresIntegrationTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    JdbcClient jdbc;

    @Autowired
    TestAccounts accounts;

    @Autowired
    MediaService media;

    @Value("${app.media.filesystem-root}")
    Path root;

    Browser admin;
    CatalogFixture catalog;
    String product;

    @BeforeEach
    void setUp() throws Exception {
        admin = StaffLogin.signedIn(mvc, accounts, "ADMINISTRATOR").browser();
        catalog = new CatalogFixture(admin);
        product = catalog.product(CatalogFixture.unique("media"), catalog.category());
    }

    ResultActions upload(Browser by, String productId, String name, String declaredType, byte[] bytes)
            throws Exception {
        return by.perform(MockMvcRequestBuilders.multipart("/api/v1/admin/products/" + productId + "/media")
            .file(new MockMultipartFile("file", name, declaredType, bytes)));
    }

    @Test
    void aRealImageIsStoredUnderAServerGeneratedKeyAndServedSafely() throws Exception {
        String id = CatalogFixture.id(upload(admin, product, "../../etc/passwd.png", "image/png",
            ImageFixtures.png(64, 48)).andExpect(status().isCreated())
            .andExpect(jsonPath("$.contentType").value("image/png")).andExpect(jsonPath("$.width").value(64))
            .andExpect(jsonPath("$.height").value(48)).andExpect(jsonPath("$.primary").value(true))
            .andReturn().getResponse().getContentAsString());
        String key = jdbc.sql("select storage_key from product_media where id = :id").param("id", UUID.fromString(id))
            .query(String.class).single();
        assertThat(key).isEqualTo("products/" + product + "/" + id + ".png").doesNotContain("passwd");
        assertThat(Files.exists(root.resolve(key))).isTrue();

        admin.get("/api/v1/admin/media/" + id + "/content").andExpect(status().isOk())
            .andExpect(content().contentType("image/png"))
            .andExpect(header().string("X-Content-Type-Options", "nosniff"))
            .andExpect(header().string("Content-Security-Policy", "default-src 'none'; sandbox"))
            .andExpect(header().string("Cache-Control", "no-store"));
        assertThat(accounts.auditActions(UUID.fromString(id))).containsExactly("MEDIA_UPLOADED");
    }

    @Test
    void theTypeComesFromTheContentNotTheNameOrDeclaredType() throws Exception {
        long before = count();
        byte[] svg = "<svg xmlns=\"http://www.w3.org/2000/svg\"><script>alert(1)</script></svg>"
            .getBytes(StandardCharsets.UTF_8);
        upload(admin, product, "photo.png", "image/png", svg).andExpect(status().isUnsupportedMediaType())
            .andExpect(jsonPath("$.code").value("UNSUPPORTED_IMAGE"));
        byte[] html = "<!doctype html><script>alert(1)</script>".getBytes(StandardCharsets.UTF_8);
        upload(admin, product, "photo.jpg", "image/jpeg", html).andExpect(status().isUnsupportedMediaType());
        byte[] polyglot = new byte[60];
        System.arraycopy(ImageFixtures.png(10, 10), 0, polyglot, 0, 33);
        upload(admin, product, "photo.png", "image/png", polyglot).andExpect(status().isUnsupportedMediaType());
        // A real JPEG sent with a misleading name is accepted as what it is.
        upload(admin, product, "photo.gif", "image/gif", ImageFixtures.jpeg(16, 16)).andExpect(status().isCreated())
            .andExpect(jsonPath("$.contentType").value("image/jpeg"));
        assertThat(count()).isEqualTo(before + 1);
    }

    @Test
    void oversizedUploadsAreRefused() throws Exception {
        byte[] big = new byte[10 * 1024 * 1024 + 1];
        System.arraycopy(ImageFixtures.png(10, 10), 0, big, 0, 8);
        upload(admin, product, "big.png", "image/png", big).andExpect(status().isContentTooLarge());
        upload(admin, product, "empty.png", "image/png", new byte[0]).andExpect(status().isBadRequest());
    }

    @Test
    void uploadsNeedCatalogManage() throws Exception {
        Browser inventory = StaffLogin.signedIn(mvc, accounts, "INVENTORY_MANAGER").browser();
        upload(inventory, product, "p.png", "image/png", ImageFixtures.png(8, 8)).andExpect(status().isForbidden());
        upload(Browser.dashboard(mvc), product, "p.png", "image/png", ImageFixtures.png(8, 8))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void imagesAreOrderedAndDescribed() throws Exception {
        String first = catalog.image(product);
        String second = catalog.image(product);
        admin.patch("/api/v1/admin/media/" + second, null, "{\"position\":0,\"altText\":{\"km\":\"រូបមុខ\"}}")
            .andExpect(status().isOk()).andExpect(jsonPath("$.position").value(0))
            .andExpect(jsonPath("$.primary").value(true)).andExpect(jsonPath("$.altText.km").value("រូបមុខ"))
            .andExpect(jsonPath("$.altText.en").value("Front view"));
        admin.patch("/api/v1/admin/media/" + first, null, "{\"storageKey\":\"../x\"}")
            .andExpect(status().isBadRequest());
        admin.delete("/api/v1/admin/media/" + first).andExpect(status().isNoContent());
        admin.get("/api/v1/admin/products/" + product).andExpect(jsonPath("$.media.length()").value(1))
            .andExpect(jsonPath("$.media[0].id").value(second));
    }

    @Test
    void theInternalOriginalIsServedOnlyForPublishedProducts() throws Exception {
        CatalogFixture.Published p = catalog.published();
        mvc.perform(MockMvcRequestBuilders.get("/api/v1/internal/media/" + p.mediaId() + "/original"))
            .andExpect(status().isOk()).andExpect(content().contentType("image/png"))
            .andExpect(header().string("X-Content-Type-Options", "nosniff"));
        String draftImage = catalog.image(product);
        mvc.perform(MockMvcRequestBuilders.get("/api/v1/internal/media/" + draftImage + "/original"))
            .andExpect(status().isNotFound());
        mvc.perform(MockMvcRequestBuilders.get("/api/v1/internal/media/" + draftImage + "/content"))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void orphanedObjectsAreRemovedAfterTheGracePeriod() throws Exception {
        String kept = catalog.image(product);
        String keptKey = jdbc.sql("select storage_key from product_media where id = :id")
            .param("id", UUID.fromString(kept)).query(String.class).single();
        String orphanKey = "products/" + product + "/" + UUID.randomUUID() + ".png";
        Path orphan = root.resolve(orphanKey);
        Files.write(orphan, ImageFixtures.png(4, 4));
        FileTime old = FileTime.from(Instant.now().minus(3, ChronoUnit.DAYS));
        Files.setLastModifiedTime(orphan, old);
        Files.setLastModifiedTime(root.resolve(keptKey), old);
        String freshKey = "products/" + product + "/" + UUID.randomUUID() + ".png";
        Files.write(root.resolve(freshKey), ImageFixtures.png(4, 4));

        assertThat(media.purgeOrphans()).isGreaterThanOrEqualTo(1);
        assertThat(Files.exists(orphan)).isFalse();
        assertThat(Files.exists(root.resolve(keptKey))).as("referenced").isTrue();
        assertThat(Files.exists(root.resolve(freshKey))).as("within the grace period").isTrue();
    }

    private long count() {
        return jdbc.sql("select count(*) from product_media where product_id = :p").param("p", UUID.fromString(product))
            .query(Long.class).single();
    }
}
