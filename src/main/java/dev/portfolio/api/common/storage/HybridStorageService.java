package dev.portfolio.api.common.storage;

import dev.portfolio.api.common.config.RuntimeSettings;
import dev.portfolio.api.common.config.RuntimeSettingsProvider;
import dev.portfolio.api.common.exception.BusinessRuleException;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.eclipse.microprofile.rest.client.inject.RestClient;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * Implementacao de {@link StorageService} com configuracao dinamica (Firebase Storage / fallback local).
 */
@ApplicationScoped
public class HybridStorageService implements StorageService {

    private static final Pattern SAFE_FILE_NAME = Pattern.compile("^[a-zA-Z0-9-]+\\.(jpg|png|webp|pdf)$");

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
        if (safeFileName == null || !SAFE_FILE_NAME.matcher(safeFileName).matches()) {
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

        byte[] payload = readAllBytes(command.tempFilePath());
        String objectName = settings.firebaseFolder() + "/" + command.targetFileName();

        FirebaseStorageRestClient.FirebaseUploadResponse response = firebaseClient.uploadObject(
                bucket,
                "media",
                objectName,
                "Bearer " + token,
                command.contentType(),
                payload
        );

        String downloadUrl = buildFirebaseDownloadUrl(bucket, objectName, response);
        return new StoredMedia(downloadUrl, command.targetFileName(), command.contentType(), command.sizeBytes());
    }

    private String buildFirebaseDownloadUrl(
            String bucket,
            String fallbackName,
            FirebaseStorageRestClient.FirebaseUploadResponse response
    ) {
        String objectName = response != null && response.name() != null ? response.name() : fallbackName;
        String encodedName = URLEncoder.encode(objectName, StandardCharsets.UTF_8);
        String baseUrl = "https://firebasestorage.googleapis.com/v0/b/" + bucket + "/o/" + encodedName + "?alt=media";

        String rawTokens = response != null ? response.downloadTokens() : null;
        if (rawTokens == null || rawTokens.isBlank()) {
            return baseUrl;
        }
        int commaIdx = rawTokens.indexOf(',');
        String firstToken = (commaIdx > 0 ? rawTokens.substring(0, commaIdx) : rawTokens).trim();
        return baseUrl + "&token=" + firstToken;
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
