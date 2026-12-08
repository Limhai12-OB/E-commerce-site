package app.commerce.catalog.internal;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Chooses the media storage adapter from {@code app.media.storage}; none is registered when it is empty. */
@Configuration(proxyBeanMethods = false)
class MediaStorageConfiguration {

    @Bean
    @ConditionalOnProperty(name = "app.media.storage", havingValue = MediaProperties.FILESYSTEM)
    MediaStorage fileSystemMediaStorage(MediaProperties properties) {
        if (properties.filesystemRoot() == null) {
            throw new IllegalStateException("app.media.filesystem-root is required for the file system adapter");
        }
        return new FileSystemMediaStorage(properties.filesystemRoot());
    }
}
