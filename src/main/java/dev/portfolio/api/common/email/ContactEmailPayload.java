package dev.portfolio.api.common.email;

import java.util.UUID;

/**
 * Dados necessarios para notificar o autor sobre uma nova mensagem de contato.
 */
public record ContactEmailPayload(
        UUID contactId,
        String senderName,
        String senderEmail,
        String subject,
        String message
) {
}
