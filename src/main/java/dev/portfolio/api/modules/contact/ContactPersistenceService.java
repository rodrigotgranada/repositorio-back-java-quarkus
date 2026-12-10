package dev.portfolio.api.modules.contact;

import dev.portfolio.api.common.email.ContactEmailPayload;
import dev.portfolio.api.common.email.EmailDeliveryStatus;
import dev.portfolio.api.common.exception.NotFoundException;
import dev.portfolio.api.modules.contact.dto.ContactMessageResponse;
import dev.portfolio.api.modules.contact.dto.ContactSubmittedResponse;
import dev.portfolio.api.modules.contact.dto.SubmitContactRequest;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.util.UUID;

/**
 * Isola transacoes curtas de persistencia do modulo de contato,
 * evitando manter conexoes JDBC abertas durante chamadas externas ao Resend.
 */
@ApplicationScoped
public class ContactPersistenceService {

    @Inject
    ContactMessageRepository repository;

    @Inject
    ContactMapper mapper;

    @Transactional
    public SavedContactResult savePending(SubmitContactRequest request) {
        ContactMessage entity = mapper.toPendingEntity(request);
        repository.persist(entity);
        return new SavedContactResult(
                new ContactSubmittedResponse(entity.getId(), "RECEIVED", entity.getCreatedAt()),
                mapper.toEmailPayload(entity)
        );
    }

    @Transactional
    public void updateEmailStatus(UUID id, EmailDeliveryStatus status) {
        repository.findByIdOptional(id)
                .ifPresent(entity -> entity.updateEmailStatus(status));
    }

    @Transactional
    public ContactMessageResponse markAsRead(UUID id) {
        ContactMessage entity = repository.findByIdOptional(id)
                .orElseThrow(() -> new NotFoundException("Contact message not found."));
        entity.markAsRead();
        return mapper.toResponse(entity);
    }

    @Transactional
    public void delete(UUID id) {
        ContactMessage entity = repository.findByIdOptional(id)
                .orElseThrow(() -> new NotFoundException("Contact message not found."));
        repository.delete(entity);
    }

    public record SavedContactResult(ContactSubmittedResponse submitted, ContactEmailPayload emailPayload) {
    }
}
