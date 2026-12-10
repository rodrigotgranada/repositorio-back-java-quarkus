package dev.portfolio.api.modules.auth.dto;

import java.time.Instant;

/**
 * Resposta de autenticacao com token JWT Bearer e metadados de expiracao em UTC.
 */
public record LoginResponse(
        String accessToken,
        String tokenType,
        Instant expiresAt,
        long expiresInSeconds,
        AdminProfileDto user
) {
}
