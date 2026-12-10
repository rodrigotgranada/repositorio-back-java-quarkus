package dev.portfolio.api.modules.contact.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Payload publico de envio de mensagem de contato (inclui campo honeypot anti-spam).
 */
public record SubmitContactRequest(
        @NotBlank(message = "Name is required")
        @Size(max = 120)
        String senderName,

        @NotBlank(message = "Email is required")
        @Email(message = "Email must be valid")
        @Size(max = 160)
        String senderEmail,

        @NotBlank(message = "Subject is required")
        @Size(max = 180)
        String subject,

        @NotBlank(message = "Message is required")
        @Size(max = 4000)
        String message,

        String website
) {
}
