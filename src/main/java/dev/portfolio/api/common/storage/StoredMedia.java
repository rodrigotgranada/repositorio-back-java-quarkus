package dev.portfolio.api.common.storage;

/**
 * Metadados do arquivo persistido no provedor de midia.
 */
public record StoredMedia(
        String url,
        String fileName,
        String contentType,
        long sizeBytes
) {
}
