package dev.portfolio.api.common.storage;

import java.nio.file.Path;

/**
 * Comando imutavel com dados validados para upload de midia.
 */
public record MediaUploadCommand(
        Path tempFilePath,
        String targetFileName,
        String contentType,
        long sizeBytes
) {
}
