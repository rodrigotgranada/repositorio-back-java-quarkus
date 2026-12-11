package dev.portfolio.api.modules.settings.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Payload de atualizacao de configuracoes operacionais e modulos ativos via /admin/settings.
 */
public record UpdateAppSettingsRequest(
        boolean emailEnabled,

        @NotBlank(message = "Email from is required")
        @Size(max = 160)
        String emailFrom,

        @Email(message = "Email to must be valid")
        @Size(max = 160)
        String emailTo,

        @NotBlank(message = "Storage provider is required")
        @Pattern(regexp = "local|firebase", message = "Storage provider must be 'local' or 'firebase'")
        String storageProvider,

        @Size(max = 160)
        String firebaseBucket,

        @NotBlank(message = "Firebase folder is required")
        @Size(max = 120)
        String firebaseFolder,

        @NotBlank(message = "Storage public base URL is required")
        @Size(max = 255)
        String storagePublicBaseUrl,

        Boolean projectsEnabled,

        Boolean aboutEnabled,

        Boolean experiencesEnabled,

        Boolean contactEnabled,

        Boolean adminLinkEnabled
) {
}
