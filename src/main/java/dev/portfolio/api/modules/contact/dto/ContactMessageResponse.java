package dev.portfolio.api.modules.contact.dto;

import dev.portfolio.api.common.email.EmailDeliveryStatus;

import java.time.Instant;
import java.util.UUID;

/**
 * DTO completo de mensagem exibido na caixa de entrada do administrador.
 */
public record ContactMessageResponse(
        UUID id,
        String senderName,
        String senderEmail,
        String subject,
        String message,
        boolean read,
        EmailDeliveryStatus emailNotificationStatus,
        Instant createdAt,
        Instant readAt
) {
}
