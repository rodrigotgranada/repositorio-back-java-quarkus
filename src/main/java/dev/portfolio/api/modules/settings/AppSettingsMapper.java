package dev.portfolio.api.modules.settings;

import dev.portfolio.api.common.config.RuntimeSettings;
import dev.portfolio.api.common.util.TextSanitizer;
import dev.portfolio.api.modules.settings.dto.AppSettingsResponse;
import dev.portfolio.api.modules.settings.dto.UpdateAppSettingsRequest;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.Locale;

/**
 * Mapper dedicado entre {@link AppSettings}, {@link RuntimeSettings} e DTOs.
 */
@ApplicationScoped
public class AppSettingsMapper {

    public AppSettingsResponse toResponse(AppSettings entity) {
        return new AppSettingsResponse(
                entity.getId(),
                entity.isEmailEnabled(),
                entity.getEmailFrom(),
                entity.getEmailTo(),
                entity.getStorageProvider(),
                entity.getFirebaseBucket(),
                entity.getFirebaseFolder(),
                entity.getStoragePublicBaseUrl(),
                entity.getUpdatedAt()
        );
    }

    public RuntimeSettings toRuntime(AppSettingsResponse dto) {
        return new RuntimeSettings(
                dto.emailEnabled(),
                dto.emailFrom(),
                dto.emailTo(),
                dto.storageProvider(),
                dto.firebaseBucket(),
                dto.firebaseFolder(),
                dto.storagePublicBaseUrl()
        );
    }

    public void applyRequest(AppSettings entity, UpdateAppSettingsRequest request) {
        entity.update(
                request.emailEnabled(),
                request.emailFrom().trim(),
                TextSanitizer.normalizeEmail(request.emailTo()),
                request.storageProvider().trim().toLowerCase(Locale.ROOT),
                TextSanitizer.trimToNull(request.firebaseBucket()),
                request.firebaseFolder().trim(),
                request.storagePublicBaseUrl().trim()
        );
    }
}
