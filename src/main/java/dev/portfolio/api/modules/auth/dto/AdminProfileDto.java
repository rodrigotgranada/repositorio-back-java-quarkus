package dev.portfolio.api.modules.auth.dto;

import java.util.UUID;

/**
 * Visao segura do usuario administrador autenticado (sem expor hash de senha).
 */
public record AdminProfileDto(
        UUID id,
        String email,
        String name,
        String role
) {
}
