package dev.portfolio.api.modules.contact;

import dev.portfolio.api.common.config.RuntimeSettingsProvider;
import dev.portfolio.api.common.email.EmailDeliveryStatus;
import dev.portfolio.api.common.email.EmailNotificationService;
import dev.portfolio.api.common.exception.NotFoundException;
import dev.portfolio.api.common.util.DateTimeUtils;
import dev.portfolio.api.common.util.PageResponse;
import dev.portfolio.api.common.util.TextSanitizer;
import dev.portfolio.api.modules.contact.dto.ContactMessageResponse;
import dev.portfolio.api.modules.contact.dto.ContactSubmittedResponse;
import dev.portfolio.api.modules.contact.dto.SubmitContactRequest;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.util.List;
import java.util.UUID;

/**
 * Orquestra envio de contato (honeypot, persistencia em transacao curta e e-mail via Virtual Thread).
 */
@ApplicationScoped
public class ContactService {

    private static final int MAX_PAGE_SIZE = 50;

    @Inject
    ContactMessageRepository repository;

    @Inject
    ContactMapper mapper;

    @Inject
    ContactPersistenceService persistenceService;

    @Inject
    EmailNotificationService emailNotificationService;

    @Inject
    RuntimeSettingsProvider settingsProvider;

    public ContactSubmittedResponse submitContact(SubmitContactRequest request) {
        if (!settingsProvider.current().contactEnabled()) {
            throw new NotFoundException("Contact module is currently disabled.");
        }
        if (TextSanitizer.trimToNull(request.website()) != null) {
            return new ContactSubmittedResponse(null, "FILTERED", DateTimeUtils.nowUtc());
        }

        ContactPersistenceService.SavedContactResult saved = persistenceService.savePending(request);
        EmailDeliveryStatus status = emailNotificationService.sendContactNotification(saved.emailPayload());
        persistenceService.updateEmailStatus(saved.submitted().id(), status);

        return saved.submitted();
    }

    public PageResponse<ContactMessageResponse> listAdmin(int page, int size) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), MAX_PAGE_SIZE);

        long total = repository.count();
        List<ContactMessageResponse> items = repository.findPaginated(safePage, safeSize).stream()
                .map(mapper::toResponse)
                .toList();
        return PageResponse.of(items, safePage, safeSize, total);
    }

    public ContactMessageResponse markAsRead(UUID id) {
        return persistenceService.markAsRead(id);
    }

    public void delete(UUID id) {
        persistenceService.delete(id);
    }
}
