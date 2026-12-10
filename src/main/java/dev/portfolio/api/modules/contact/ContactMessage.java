package dev.portfolio.api.modules.contact;

import dev.portfolio.api.common.email.EmailDeliveryStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

/**
 * Mensagem recebida pelo formulario publico de contato.
 */
@Entity
@Table(name = "contact_messages")
public class ContactMessage {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "sender_name", nullable = false, length = 120)
    private String senderName;

    @Column(name = "sender_email", nullable = false, length = 160)
    private String senderEmail;

    @Column(name = "subject", nullable = false, length = 180)
    private String subject;

    @Column(name = "message", nullable = false, columnDefinition = "TEXT")
    private String message;

    @Column(name = "is_read", nullable = false)
    private boolean read;

    @Enumerated(EnumType.STRING)
    @Column(name = "email_notification_status", nullable = false, length = 32)
    private EmailDeliveryStatus emailNotificationStatus;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "read_at")
    private Instant readAt;

    protected ContactMessage() {
        // Requerido pelo Hibernate ORM
    }

    public static ContactMessage createPending(String senderName, String senderEmail, String subject, String message) {
        ContactMessage entity = new ContactMessage();
        entity.id = UUID.randomUUID();
        entity.senderName = senderName;
        entity.senderEmail = senderEmail;
        entity.subject = subject;
        entity.message = message;
        entity.read = false;
        entity.emailNotificationStatus = EmailDeliveryStatus.PENDING;
        return entity;
    }

    public void updateEmailStatus(EmailDeliveryStatus status) {
        this.emailNotificationStatus = status;
    }

    public void markAsRead() {
        if (!this.read) {
            this.read = true;
            this.readAt = Instant.now();
        }
    }

    @PrePersist
    void onCreate() {
        if (this.id == null) {
            this.id = UUID.randomUUID();
        }
        this.createdAt = Instant.now();
    }

    public UUID getId() { return id; }
    public String getSenderName() { return senderName; }
    public String getSenderEmail() { return senderEmail; }
    public String getSubject() { return subject; }
    public String getMessage() { return message; }
    public boolean isRead() { return read; }
    public EmailDeliveryStatus getEmailNotificationStatus() { return emailNotificationStatus; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getReadAt() { return readAt; }
}
