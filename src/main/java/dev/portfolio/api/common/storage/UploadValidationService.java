package dev.portfolio.api.common.storage;

import dev.portfolio.api.common.exception.BusinessRuleException;
import jakarta.enterprise.context.ApplicationScoped;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.Normalizer;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Valida tamanho, extensao segura, tipo MIME e assinatura binaria (magic bytes) de uploads.
 */
@ApplicationScoped
public class UploadValidationService {

    private static final Map<String, String> ALLOWED_EXTENSIONS = Map.of(
            "image/jpeg", ".jpg",
            "image/png", ".png",
            "image/webp", ".webp",
            "application/pdf", ".pdf"
    );

    private static final Set<String> ALLOWED_FILE_EXTENSIONS = Set.of(".jpg", ".jpeg", ".png", ".webp", ".pdf");

    @ConfigProperty(name = "portfolio.storage.max-size-bytes", defaultValue = "10485760")
    long maxSizeBytes;

    public MediaUploadCommand validateAndPrepare(Path filePath, String originalFileName, String contentType, long size) {
        if (filePath == null || !Files.exists(filePath) || size <= 0) {
            throw new BusinessRuleException("Uploaded file must not be empty.");
        }
        if (size > maxSizeBytes) {
            throw new BusinessRuleException("Uploaded file exceeds the maximum allowed size.");
        }

        String normalizedMime = normalizeMime(contentType);
        String expectedExt = ALLOWED_EXTENSIONS.get(normalizedMime);
        if (expectedExt == null) {
            throw new BusinessRuleException("Unsupported media type. Allowed: JPEG, PNG, WEBP, PDF.");
        }

        validateOriginalExtension(originalFileName);
        byte[] header = readHeaderBytes(filePath);
        if (!matchesMagicBytes(normalizedMime, header)) {
            throw new BusinessRuleException("File binary signature does not match declared content type.");
        }

        String safeFileName = buildSafeFileName(originalFileName, expectedExt);
        return new MediaUploadCommand(filePath, safeFileName, normalizedMime, size);
    }

    private String buildSafeFileName(String originalFileName, String expectedExt) {
        if (originalFileName == null || originalFileName.isBlank()) {
            return UUID.randomUUID() + expectedExt;
        }
        String fileOnly = originalFileName.trim();
        int slash = Math.max(fileOnly.lastIndexOf('/'), fileOnly.lastIndexOf('\\'));
        if (slash >= 0) {
            fileOnly = fileOnly.substring(slash + 1);
        }
        int dot = fileOnly.lastIndexOf('.');
        String rawBase = dot > 0 ? fileOnly.substring(0, dot) : fileOnly;

        String ascii = Normalizer.normalize(rawBase, Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "");
        String sanitized = ascii
                .replaceAll("[^a-zA-Z0-9._-]+", "-")
                .replaceAll("-{2,}", "-")
                .replaceAll("^[.-]+|[.-]+$", "");

        if (sanitized.isBlank() || "blob".equalsIgnoreCase(sanitized) || sanitized.contains("..")) {
            return UUID.randomUUID() + expectedExt;
        }
        if (sanitized.length() > 80) {
            sanitized = sanitized.substring(0, 80);
        }
        return sanitized + expectedExt;
    }

    private String normalizeMime(String contentType) {
        if (contentType == null) {
            return "";
        }
        int semicolon = contentType.indexOf(';');
        String base = semicolon >= 0 ? contentType.substring(0, semicolon) : contentType;
        return base.trim().toLowerCase(Locale.ROOT);
    }

    private void validateOriginalExtension(String originalFileName) {
        if (originalFileName == null || originalFileName.isBlank()) {
            return;
        }
        String lower = originalFileName.trim().toLowerCase(Locale.ROOT);
        int dotIdx = lower.lastIndexOf('.');
        String ext = dotIdx >= 0 ? lower.substring(dotIdx) : "";
        if (!ALLOWED_FILE_EXTENSIONS.contains(ext)) {
            throw new BusinessRuleException("Unsupported file extension.");
        }
    }

    private byte[] readHeaderBytes(Path filePath) {
        try (InputStream in = Files.newInputStream(filePath)) {
            return in.readNBytes(12);
        } catch (IOException ex) {
            throw new BusinessRuleException("Unable to read uploaded file contents.");
        }
    }

    private boolean matchesMagicBytes(String mimeType, byte[] header) {
        return switch (mimeType) {
            case "image/png" -> header.length >= 4
                    && (header[0] & 0xFF) == 0x89
                    && header[1] == 0x50
                    && header[2] == 0x4E
                    && header[3] == 0x47;
            case "image/jpeg" -> header.length >= 3
                    && (header[0] & 0xFF) == 0xFF
                    && (header[1] & 0xFF) == 0xD8
                    && (header[2] & 0xFF) == 0xFF;
            case "image/webp" -> header.length >= 12
                    && header[0] == 'R' && header[1] == 'I' && header[2] == 'F' && header[3] == 'F'
                    && header[8] == 'W' && header[9] == 'E' && header[10] == 'B' && header[11] == 'P';
            case "application/pdf" -> header.length >= 4
                    && header[0] == '%' && header[1] == 'P' && header[2] == 'D' && header[3] == 'F';
            default -> false;
        };
    }
}
