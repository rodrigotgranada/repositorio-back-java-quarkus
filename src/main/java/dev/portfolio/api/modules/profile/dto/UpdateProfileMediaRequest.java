package dev.portfolio.api.modules.profile.dto;

import jakarta.validation.constraints.Size;

/**
 * Payload parcial para atualizacao de URLs de avatar e curriculo PDF.
 */
public record UpdateProfileMediaRequest(
        @Size(max = 500)
        String avatarUrl,

        @Size(max = 500)
        String resumePdfUrl
) {
}
