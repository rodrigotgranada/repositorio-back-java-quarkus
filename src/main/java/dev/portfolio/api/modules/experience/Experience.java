package dev.portfolio.api.modules.experience;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

/**
 * Entidade de experiencia profissional ou formacao academica em UTC.
 */
@Entity
@Table(name = "experiences")
public class Experience {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "title", nullable = false, length = 140)
    private String title;

    @Column(name = "organization", nullable = false, length = 140)
    private String organization;

    @Enumerated(EnumType.STRING)
    @Column(name = "experience_type", nullable = false, length = 32)
    private ExperienceType type;

    @Column(name = "location", length = 120)
    private String location;

    @Column(name = "start_date", nullable = false)
    private Instant startDate;

    @Column(name = "end_date")
    private Instant endDate;

    @Column(name = "is_current", nullable = false)
    private boolean current;

    @Column(name = "description", nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column(name = "highlights", columnDefinition = "TEXT")
    private String highlights;

    @Column(name = "display_order", nullable = false)
    private int displayOrder;

    @Column(name = "is_deleted", nullable = false)
    private boolean deleted;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected Experience() {
        // Requerido pelo Hibernate ORM
    }

    public static Experience createNew() {
        Experience exp = new Experience();
        exp.id = UUID.randomUUID();
        exp.deleted = false;
        return exp;
    }

    public void update(
            String title,
            String organization,
            ExperienceType type,
            String location,
            Instant startDate,
            Instant endDate,
            boolean current,
            String description,
            String highlights,
            int displayOrder
    ) {
        this.title = title;
        this.organization = organization;
        this.type = type;
        this.location = location;
        this.startDate = startDate;
        this.endDate = current ? null : endDate;
        this.current = current;
        this.description = description;
        this.highlights = highlights;
        this.displayOrder = displayOrder;
    }

    public void markDeleted() {
        this.deleted = true;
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
    public String getOrganization() { return organization; }
    public ExperienceType getType() { return type; }
    public String getLocation() { return location; }
    public Instant getStartDate() { return startDate; }
    public Instant getEndDate() { return endDate; }
    public boolean isCurrent() { return current; }
    public String getDescription() { return description; }
    public String getHighlights() { return highlights; }
    public int getDisplayOrder() { return displayOrder; }
    public boolean isDeleted() { return deleted; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
