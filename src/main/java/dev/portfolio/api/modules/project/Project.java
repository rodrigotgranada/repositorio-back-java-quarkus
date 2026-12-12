package dev.portfolio.api.modules.project;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Entidade de projeto e estudo de caso arquitetural.
 */
@Entity
@Table(name = "projects")
public class Project {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "title", nullable = false, length = 160)
    private String title;

    @Column(name = "slug", nullable = false, unique = true, length = 180)
    private String slug;

    @Column(name = "summary", nullable = false, length = 500)
    private String summary;

    @Column(name = "problem_statement", nullable = false, columnDefinition = "TEXT")
    private String problemStatement;

    @Column(name = "architecture_decisions", nullable = false, columnDefinition = "TEXT")
    private String architectureDecisions;

    @Column(name = "trade_offs", nullable = false, columnDefinition = "TEXT")
    private String tradeOffs;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 32)
    private ProjectStatus status;

    @Column(name = "featured", nullable = false)
    private boolean featured;

    @Column(name = "is_published", nullable = false)
    private boolean published;

    @Column(name = "is_deleted", nullable = false)
    private boolean deleted;

    @Column(name = "cover_image_url", length = 500)
    private String coverImageUrl;

    @Column(name = "live_url", length = 500)
    private String liveUrl;

    @Column(name = "repository_url", length = 500)
    private String repositoryUrl;

    @Column(name = "is_repository_private", nullable = false)
    private boolean repositoryPrivate;

    @Column(name = "repository_note", length = 300)
    private String repositoryNote;

    @Column(name = "display_order", nullable = false)
    private int displayOrder;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @OneToMany(mappedBy = "project", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @OrderBy("displayOrder ASC")
    private List<ProjectTag> tags = new ArrayList<>();

    @OneToMany(mappedBy = "project", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @OrderBy("displayOrder ASC")
    private List<ProjectMedia> gallery = new ArrayList<>();

    protected Project() {
        // Requerido pelo Hibernate ORM
    }

    public static Project createNew() {
        Project project = new Project();
        project.id = UUID.randomUUID();
        project.deleted = false;
        return project;
    }

    public void updateContent(
            String title,
            String slug,
            String summary,
            String problemStatement,
            String architectureDecisions,
            String tradeOffs,
            ProjectStatus status,
            boolean featured,
            boolean published,
            int displayOrder
    ) {
        this.title = title;
        this.slug = slug;
        this.summary = summary;
        this.problemStatement = problemStatement;
        this.architectureDecisions = architectureDecisions;
        this.tradeOffs = tradeOffs;
        this.status = status;
        this.featured = featured;
        this.published = published;
        this.displayOrder = displayOrder;
    }

    public void updateDisplayOrder(int displayOrder) {
        this.displayOrder = displayOrder;
    }

    public void updateLinksAndMedia(
            String coverImageUrl,
            String liveUrl,
            String repositoryUrl,
            boolean repositoryPrivate,
            String repositoryNote
    ) {
        this.coverImageUrl = coverImageUrl;
        this.liveUrl = liveUrl;
        this.repositoryUrl = repositoryPrivate ? null : repositoryUrl;
        this.repositoryPrivate = repositoryPrivate;
        this.repositoryNote = repositoryNote;
    }

    public void replaceTags(List<ProjectTag> newTags) {
        this.tags.clear();
        if (newTags != null) {
            this.tags.addAll(newTags);
        }
    }

    public void replaceGallery(List<ProjectMedia> newMedia) {
        this.gallery.clear();
        if (newMedia != null) {
            this.gallery.addAll(newMedia);
        }
    }

    public void markDeleted() {
        this.deleted = true;
        this.published = false;
    }

    @PrePersist
    void onCreate() {
        Instant now = Instant.now();
        if (this.id == null) {
            this.id = UUID.randomUUID();
        }
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        this.updatedAt = Instant.now();
    }

    public UUID getId() { return id; }
    public String getTitle() { return title; }
    public String getSlug() { return slug; }
    public String getSummary() { return summary; }
    public String getProblemStatement() { return problemStatement; }
    public String getArchitectureDecisions() { return architectureDecisions; }
    public String getTradeOffs() { return tradeOffs; }
    public ProjectStatus getStatus() { return status; }
    public boolean isFeatured() { return featured; }
    public boolean isPublished() { return published; }
    public boolean isDeleted() { return deleted; }
    public String getCoverImageUrl() { return coverImageUrl; }
    public String getLiveUrl() { return liveUrl; }
    public String getRepositoryUrl() { return repositoryUrl; }
    public boolean isRepositoryPrivate() { return repositoryPrivate; }
    public String getRepositoryNote() { return repositoryNote; }
    public int getDisplayOrder() { return displayOrder; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public List<ProjectTag> getTags() { return tags; }
    public List<ProjectMedia> getGallery() { return gallery; }
}
