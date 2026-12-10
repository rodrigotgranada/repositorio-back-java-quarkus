package dev.portfolio.api.modules.project;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

/**
 * Print de arquitetura ou tela vinculado a galeria de um estudo de caso.
 */
@Entity
@Table(name = "project_media")
public class ProjectMedia {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "project_id", nullable = false)
    private Project project;

    @Column(name = "image_url", nullable = false, length = 500)
    private String imageUrl;

    @Column(name = "caption", length = 240)
    private String caption;

    @Column(name = "display_order", nullable = false)
    private int displayOrder;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected ProjectMedia() {
        // Requerido pelo Hibernate ORM
    }

    public static ProjectMedia create(Project project, String imageUrl, String caption, int displayOrder) {
        ProjectMedia media = new ProjectMedia();
        media.id = UUID.randomUUID();
        media.project = project;
        media.imageUrl = imageUrl;
        media.caption = caption;
        media.displayOrder = displayOrder;
        return media;
    }

    @PrePersist
    void onCreate() {
        if (this.id == null) {
            this.id = UUID.randomUUID();
        }
        this.createdAt = Instant.now();
    }

    public UUID getId() { return id; }
    public Project getProject() { return project; }
    public String getImageUrl() { return imageUrl; }
    public String getCaption() { return caption; }
    public int getDisplayOrder() { return displayOrder; }
    public Instant getCreatedAt() { return createdAt; }
}
