package dev.portfolio.api.common.storage;

import java.nio.file.Path;
import java.util.Optional;

/**
 * Contrato de armazenamento de midias binarias (Firebase Storage / fallback local).
 */
public interface StorageService {

    StoredMedia store(MediaUploadCommand command);

    Optional<LocalMediaFile> loadLocal(String safeFileName);

    record LocalMediaFile(Path path, String contentType) {
    }
}
