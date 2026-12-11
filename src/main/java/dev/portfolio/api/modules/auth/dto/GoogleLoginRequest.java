package dev.portfolio.api.modules.auth.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Payload enviado pelo frontend com o ID Token do Firebase Authentication (Google Sign-In).
 */
public record GoogleLoginRequest(
        @NotBlank(message = "Firebase ID token is required")
        String idToken
) {
}
