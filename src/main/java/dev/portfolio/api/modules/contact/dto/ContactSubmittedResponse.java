package dev.portfolio.api.modules.contact.dto;

import java.time.Instant;
import java.util.UUID;

/**
 * Confirmacao publica de envio de contato.
 */
public record ContactSubmittedResponse(
        UUID id,
        String status,
        Instant createdAt
) {
}
