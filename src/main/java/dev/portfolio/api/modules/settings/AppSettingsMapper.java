package dev.portfolio.api.modules.settings;

import dev.portfolio.api.common.config.RuntimeSettings;
import dev.portfolio.api.common.util.TextSanitizer;
import dev.portfolio.api.modules.settings.dto.AppSettingsResponse;
import dev.portfolio.api.modules.settings.dto.PublicSiteConfigResponse;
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
                entity.isProjectsEnabled(),
                entity.isAboutEnabled(),
                entity.isExperiencesEnabled(),
                entity.isContactEnabled(),
                entity.isAdminLinkEnabled(),
                entity.getUpdatedAt()
        );
    }

    public PublicSiteConfigResponse toPublicConfig(AppSettingsResponse dto) {
        return new PublicSiteConfigResponse(
                dto.projectsEnabled(),
                dto.aboutEnabled(),
                dto.experiencesEnabled(),
                dto.contactEnabled(),
                dto.adminLinkEnabled()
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
                dto.storagePublicBaseUrl(),
                dto.projectsEnabled(),
                dto.aboutEnabled(),
                dto.experiencesEnabled(),
                dto.contactEnabled(),
                dto.adminLinkEnabled()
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
                request.storagePublicBaseUrl().trim(),
                request.projectsEnabled() != null ? request.projectsEnabled() : entity.isProjectsEnabled(),
                request.aboutEnabled() != null ? request.aboutEnabled() : entity.isAboutEnabled(),
                request.experiencesEnabled() != null ? request.experiencesEnabled() : entity.isExperiencesEnabled(),
                request.contactEnabled() != null ? request.contactEnabled() : entity.isContactEnabled(),
                request.adminLinkEnabled() != null ? request.adminLinkEnabled() : entity.isAdminLinkEnabled()
        );
    }
}
