package dev.portfolio.api.common.storage;

import dev.portfolio.api.common.config.RuntimeSettings;
import dev.portfolio.api.common.config.RuntimeSettingsProvider;
import dev.portfolio.api.common.exception.BusinessRuleException;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.eclipse.microprofile.rest.client.inject.RestClient;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;
import java.util.regex.Pattern;

/**
 * Implementacao de {@link StorageService} com configuracao dinamica (Firebase Storage / fallback local).
 */
@ApplicationScoped
public class HybridStorageService implements StorageService {

    private static final Pattern SAFE_FILE_NAME = Pattern.compile("^[a-zA-Z0-9._-]+\\.(jpg|png|webp|pdf)$");

    @ConfigProperty(name = "portfolio.storage.local-dir", defaultValue = "uploads")
    String localDir;

    @Inject
    FirebaseAccessTokenProvider tokenProvider;

    @Inject
    RuntimeSettingsProvider settingsProvider;

    @Inject
    @RestClient
    FirebaseStorageRestClient firebaseClient;

    @Override
    public StoredMedia store(MediaUploadCommand command) {
        RuntimeSettings settings = settingsProvider.current();
        String provider = settings.storageProvider();
        String normalized = provider != null ? provider.trim().toLowerCase(Locale.ROOT) : "local";

        return switch (normalized) {
            case "firebase" -> storeInFirebase(command, settings);
            case "local" -> storeLocally(command, settings);
            default -> throw new BusinessRuleException("Unsupported storage provider: " + provider);
        };
    }

    @Override
    public Optional<LocalMediaFile> loadLocal(String safeFileName) {
        if (safeFileName == null || safeFileName.contains("..") || !SAFE_FILE_NAME.matcher(safeFileName).matches()) {
            return Optional.empty();
        }
        Path root = Path.of(localDir).toAbsolutePath().normalize();
        Path resolved = root.resolve(safeFileName).normalize();
        if (!resolved.startsWith(root) || !Files.isRegularFile(resolved)) {
            return Optional.empty();
        }
        return Optional.of(new LocalMediaFile(resolved, resolveContentType(safeFileName)));
    }

    private StoredMedia storeLocally(MediaUploadCommand command, RuntimeSettings settings) {
        try {
            Path root = Path.of(localDir).toAbsolutePath().normalize();
            Files.createDirectories(root);
            Path target = root.resolve(command.targetFileName()).normalize();
            Files.copy(command.tempFilePath(), target, StandardCopyOption.REPLACE_EXISTING);

            String baseUrl = settings.storagePublicBaseUrl();
            String base = baseUrl.endsWith("/")
                    ? baseUrl.substring(0, baseUrl.length() - 1)
                    : baseUrl;
            String url = base + "/" + command.targetFileName();
            return new StoredMedia(url, command.targetFileName(), command.contentType(), command.sizeBytes());
        } catch (IOException ex) {
            throw new BusinessRuleException("Failed to persist uploaded file locally.");
        }
    }

    private StoredMedia storeInFirebase(MediaUploadCommand command, RuntimeSettings settings) {
        String bucket = Optional.ofNullable(settings.firebaseBucket())
                .map(String::trim)
                .filter(s -> !s.isBlank())
                .orElseThrow(() -> new BusinessRuleException("Firebase storage bucket is not configured."));
        String token = tokenProvider.getAccessToken();

        byte[] fileBytes = readAllBytes(command.tempFilePath());
        String objectName = settings.firebaseFolder() + "/" + command.targetFileName();
        String downloadToken = UUID.randomUUID().toString();
        String boundary = "portfolio-" + UUID.randomUUID();
        byte[] multipartBody = buildMultipartRelatedBody(boundary, objectName, command.contentType(), downloadToken, fileBytes);

        FirebaseStorageRestClient.GcsUploadResponse response = firebaseClient.uploadMultipart(
                bucket,
                "multipart",
                "Bearer " + token,
                "multipart/related; boundary=" + boundary,
                multipartBody
        );

        String savedName = response != null && response.name() != null ? response.name() : objectName;
        String encodedName = URLEncoder.encode(savedName, StandardCharsets.UTF_8);
        String downloadUrl = "https://firebasestorage.googleapis.com/v0/b/"
                + bucket + "/o/" + encodedName + "?alt=media&token=" + downloadToken;

        return new StoredMedia(downloadUrl, command.targetFileName(), command.contentType(), command.sizeBytes());
    }

    private byte[] buildMultipartRelatedBody(
            String boundary,
            String objectName,
            String contentType,
            String downloadToken,
            byte[] fileBytes
    ) {
        String metadataJson = "{\"name\":\"" + escapeJson(objectName)
                + "\",\"metadata\":{\"firebaseStorageDownloadTokens\":\"" + downloadToken + "\"}}";

        String head = "--" + boundary + "\r\n"
                + "Content-Type: application/json; charset=UTF-8\r\n\r\n"
                + metadataJson + "\r\n"
                + "--" + boundary + "\r\n"
                + "Content-Type: " + contentType + "\r\n\r\n";
        String tail = "\r\n--" + boundary + "--\r\n";

        ByteArrayOutputStream out = new ByteArrayOutputStream(head.length() + fileBytes.length + tail.length());
        out.writeBytes(head.getBytes(StandardCharsets.UTF_8));
        out.writeBytes(fileBytes);
        out.writeBytes(tail.getBytes(StandardCharsets.UTF_8));
        return out.toByteArray();
    }

    private String escapeJson(String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    private byte[] readAllBytes(Path filePath) {
        try {
            return Files.readAllBytes(filePath);
        } catch (IOException ex) {
            throw new BusinessRuleException("Failed to read uploaded media bytes.");
        }
    }

    private String resolveContentType(String fileName) {
        int dotIdx = fileName.lastIndexOf('.');
        String ext = dotIdx >= 0 ? fileName.substring(dotIdx).toLowerCase(Locale.ROOT) : "";
        return switch (ext) {
            case ".png" -> "image/png";
            case ".webp" -> "image/webp";
            case ".pdf" -> "application/pdf";
            default -> "image/jpeg";
        };
    }
}
