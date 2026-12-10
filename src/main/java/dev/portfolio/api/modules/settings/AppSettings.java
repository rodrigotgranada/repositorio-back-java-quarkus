package dev.portfolio.api.modules.settings;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

/**
 * Configuracoes operacionais persistidas no PostgreSQL e editaveis via painel admin.
 */
@Entity
@Table(name = "app_settings")
public class AppSettings {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "email_enabled", nullable = false)
    private boolean emailEnabled;

    @Column(name = "email_from", nullable = false, length = 160)
    private String emailFrom;

    @Column(name = "email_to", length = 160)
    private String emailTo;

    @Column(name = "storage_provider", nullable = false, length = 32)
    private String storageProvider;

    @Column(name = "firebase_bucket", length = 160)
    private String firebaseBucket;

    @Column(name = "firebase_folder", nullable = false, length = 120)
    private String firebaseFolder;

    @Column(name = "storage_public_base_url", nullable = false, length = 255)
    private String storagePublicBaseUrl;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected AppSettings() {
        // Requerido pelo Hibernate ORM
    }

    public static AppSettings createDefault(
            boolean emailEnabled,
            String emailFrom,
            String emailTo,
            String storageProvider,
            String firebaseBucket,
            String firebaseFolder,
            String storagePublicBaseUrl
    ) {
        AppSettings settings = new AppSettings();
        settings.id = UUID.randomUUID();
        settings.update(
                emailEnabled,
                emailFrom,
                emailTo,
                storageProvider,
                firebaseBucket,
                firebaseFolder,
                storagePublicBaseUrl
        );
        return settings;
    }

    public void update(
            boolean emailEnabled,
            String emailFrom,
            String emailTo,
            String storageProvider,
            String firebaseBucket,
            String firebaseFolder,
            String storagePublicBaseUrl
    ) {
        this.emailEnabled = emailEnabled;
        this.emailFrom = emailFrom;
        this.emailTo = emailTo;
        this.storageProvider = storageProvider;
        this.firebaseBucket = firebaseBucket;
        this.firebaseFolder = firebaseFolder;
        this.storagePublicBaseUrl = storagePublicBaseUrl;
    }

    @PrePersist
    @PreUpdate
    void touchTimestamp() {
        if (this.id == null) {
            this.id = UUID.randomUUID();
        }
        this.updatedAt = Instant.now();
    }

    public UUID getId() { return id; }
    public boolean isEmailEnabled() { return emailEnabled; }
    public String getEmailFrom() { return emailFrom; }
    public String getEmailTo() { return emailTo; }
    public String getStorageProvider() { return storageProvider; }
    public String getFirebaseBucket() { return firebaseBucket; }
    public String getFirebaseFolder() { return firebaseFolder; }
    public String getStoragePublicBaseUrl() { return storagePublicBaseUrl; }
    public Instant getUpdatedAt() { return updatedAt; }
}
