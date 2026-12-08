package app.commerce.catalog.internal;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

/**
 * Local development adapter (INTEGRATION_DESIGN.md Section 5): one file per key under a root directory. Keys are
 * checked against {@link MediaStorage#KEY} and the resolved path must stay inside the root, so no key can reach another
 * directory (path traversal). Files are written to a temporary name and moved into place, so a reader never sees half
 * a file, and an existing object is never overwritten.
 */
final class FileSystemMediaStorage implements MediaStorage {

    private final Path root;

    FileSystemMediaStorage(Path root) {
        try {
            Files.createDirectories(root);
            this.root = root.toRealPath();
        } catch (IOException e) {
            throw new UncheckedIOException("Media directory is not usable", e);
        }
    }

    Path resolve(String key) {
        Path path = root.resolve(MediaStorage.requireValidKey(key)).normalize();
        if (!path.startsWith(root)) {
            throw new IllegalArgumentException("Media key leaves the storage root");
        }
        return path;
    }

    @Override
    public void put(String key, byte[] content) {
        Path target = resolve(key);
        try {
            Files.createDirectories(target.getParent());
            Path temporary = Files.createTempFile(target.getParent(), ".upload-", ".tmp");
            try {
                Files.write(temporary, content);
                if (Files.exists(target)) {
                    throw new FileAlreadyExistsException(key);
                }
                try {
                    Files.move(temporary, target, StandardCopyOption.ATOMIC_MOVE);
                } catch (AtomicMoveNotSupportedException e) {
                    Files.move(temporary, target);
                }
            } finally {
                Files.deleteIfExists(temporary);
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Media could not be stored", e);
        }
    }

    @Override
    public Optional<byte[]> read(String key) {
        try {
            return Optional.of(Files.readAllBytes(resolve(key)));
        } catch (NoSuchFileException e) {
            return Optional.empty();
        } catch (IOException e) {
            throw new UncheckedIOException("Media could not be read", e);
        }
    }

    @Override
    public void delete(String key) {
        try {
            Files.deleteIfExists(resolve(key));
        } catch (IOException e) {
            throw new UncheckedIOException("Media could not be deleted", e);
        }
    }

    @Override
    public List<String> keysOlderThan(Instant olderThan) {
        Path products = root.resolve("products");
        if (!Files.isDirectory(products)) {
            return List.of();
        }
        try (Stream<Path> files = Files.walk(products, 2)) {
            return files.filter(Files::isRegularFile).filter(p -> {
                try {
                    return Files.getLastModifiedTime(p).toInstant().isBefore(olderThan);
                } catch (IOException e) {
                    return false;
                }
            }).map(p -> root.relativize(p).toString().replace('\\', '/'))
                .filter(k -> MediaStorage.KEY.matcher(k).matches()).toList();
        } catch (IOException e) {
            throw new UncheckedIOException("Media directory could not be listed", e);
        }
    }
}
