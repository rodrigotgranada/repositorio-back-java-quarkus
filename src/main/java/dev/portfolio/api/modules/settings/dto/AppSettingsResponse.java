package dev.portfolio.api.modules.settings.dto;

import java.time.Instant;
import java.util.UUID;

/**
 * Visao completa das configuracoes operacionais gerenciadas pelo painel admin.
 */
public record AppSettingsResponse(
        UUID id,
        boolean emailEnabled,
        String emailFrom,
        String emailTo,
        String storageProvider,
        String firebaseBucket,
        String firebaseFolder,
        String storagePublicBaseUrl,
        boolean projectsEnabled,
        boolean aboutEnabled,
        boolean experiencesEnabled,
        boolean contactEnabled,
        boolean adminLinkEnabled,
        Instant updatedAt
) {
}
