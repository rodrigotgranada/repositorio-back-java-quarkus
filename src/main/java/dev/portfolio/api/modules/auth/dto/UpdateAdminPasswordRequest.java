package dev.portfolio.api.modules.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Payload administrativo para definir ou alterar a senha de acesso alternativo.
 */
public record UpdateAdminPasswordRequest(
        @NotBlank(message = "New password is required")
        @Size(min = 8, max = 160, message = "New password must be between 8 and 160 characters")
        String newPassword
) {
}
