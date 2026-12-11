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
 * Configuracoes operacionais e ativacao de modulos persistidas no PostgreSQL.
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

    @Column(name = "projects_enabled", nullable = false)
    private boolean projectsEnabled = true;

    @Column(name = "about_enabled", nullable = false)
    private boolean aboutEnabled = true;

    @Column(name = "experiences_enabled", nullable = false)
    private boolean experiencesEnabled = true;

    @Column(name = "contact_enabled", nullable = false)
    private boolean contactEnabled = true;

    @Column(name = "admin_link_enabled", nullable = false)
    private boolean adminLinkEnabled = true;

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
                storagePublicBaseUrl,
                true,
                true,
                true,
                true,
                true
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
            String storagePublicBaseUrl,
            boolean projectsEnabled,
            boolean aboutEnabled,
            boolean experiencesEnabled,
            boolean contactEnabled,
            boolean adminLinkEnabled
    ) {
        this.emailEnabled = emailEnabled;
        this.emailFrom = emailFrom;
        this.emailTo = emailTo;
        this.storageProvider = storageProvider;
        this.firebaseBucket = firebaseBucket;
        this.firebaseFolder = firebaseFolder;
        this.storagePublicBaseUrl = storagePublicBaseUrl;
        this.projectsEnabled = projectsEnabled;
        this.aboutEnabled = aboutEnabled;
        this.experiencesEnabled = experiencesEnabled;
        this.contactEnabled = contactEnabled;
        this.adminLinkEnabled = adminLinkEnabled;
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
    public boolean isProjectsEnabled() { return projectsEnabled; }
    public boolean isAboutEnabled() { return aboutEnabled; }
    public boolean isExperiencesEnabled() { return experiencesEnabled; }
    public boolean isContactEnabled() { return contactEnabled; }
    public boolean isAdminLinkEnabled() { return adminLinkEnabled; }
    public Instant getUpdatedAt() { return updatedAt; }
}
