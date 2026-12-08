package app.commerce.catalog.internal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Server-generated keys only; no key can leave the storage root (path traversal). */
class FileSystemMediaStorageTest {

    @TempDir
    Path root;

    @Test
    void storesReadsAndDeletesByKey() {
        FileSystemMediaStorage storage = new FileSystemMediaStorage(root);
        String key = "products/" + UUID.randomUUID() + "/" + UUID.randomUUID() + ".png";
        storage.put(key, new byte[] {1, 2, 3});
        assertThat(storage.read(key)).hasValueSatisfying(b -> assertThat(b).containsExactly(1, 2, 3));
        assertThat(storage.keysOlderThan(Instant.now().plusSeconds(60))).containsExactly(key);
        assertThat(storage.keysOlderThan(Instant.now().minusSeconds(3600))).isEmpty();
        assertThatThrownBy(() -> storage.put(key, new byte[] {9})).as("no overwrite").isInstanceOf(RuntimeException.class);
        storage.delete(key);
        assertThat(storage.read(key)).isEmpty();
    }

    @Test
    void refusesKeysThatAreNotServerGenerated() throws Exception {
        FileSystemMediaStorage storage = new FileSystemMediaStorage(root);
        Files.writeString(root.getParent().resolve("secret.txt"), "secret");
        String product = UUID.randomUUID().toString();
        for (String key : new String[] {"../secret.txt", "products/../../secret.txt", "/etc/passwd",
                "products/" + product + "/../../secret.png", "products/" + product + "/x.svg",
                "products/" + product + "/" + UUID.randomUUID() + ".html", "products\\..\\secret.png", "", null}) {
            assertThatThrownBy(() -> storage.read(key)).as(String.valueOf(key))
                .isInstanceOf(IllegalArgumentException.class);
            assertThatThrownBy(() -> storage.put(key, new byte[] {1})).as(String.valueOf(key))
                .isInstanceOf(IllegalArgumentException.class);
        }
    }
}
