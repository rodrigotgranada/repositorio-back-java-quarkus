package dev.portfolio.api.modules.contact;

import dev.portfolio.api.common.email.ContactEmailPayload;
import dev.portfolio.api.common.util.TextSanitizer;
import dev.portfolio.api.modules.contact.dto.ContactMessageResponse;
import dev.portfolio.api.modules.contact.dto.SubmitContactRequest;
import jakarta.enterprise.context.ApplicationScoped;

/**
 * Mapper dedicado entre {@link ContactMessage} e DTOs de contato/e-mail.
 */
@ApplicationScoped
public class ContactMapper {

    public ContactMessage toPendingEntity(SubmitContactRequest request) {
        return ContactMessage.createPending(
                request.senderName().trim(),
                TextSanitizer.normalizeEmail(request.senderEmail()),
                request.subject().trim(),
                request.message().trim()
        );
    }

    public ContactEmailPayload toEmailPayload(ContactMessage entity) {
        return new ContactEmailPayload(
                entity.getId(),
                entity.getSenderName(),
                entity.getSenderEmail(),
                entity.getSubject(),
                entity.getMessage()
        );
    }

    public ContactMessageResponse toResponse(ContactMessage entity) {
        return new ContactMessageResponse(
                entity.getId(),
                entity.getSenderName(),
                entity.getSenderEmail(),
                entity.getSubject(),
                entity.getMessage(),
                entity.isRead(),
                entity.getEmailNotificationStatus(),
                entity.getCreatedAt(),
                entity.getReadAt()
        );
    }
}
