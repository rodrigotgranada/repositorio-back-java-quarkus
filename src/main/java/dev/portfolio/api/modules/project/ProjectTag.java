package dev.portfolio.api.modules.project;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.util.UUID;

/**
 * Tag de tecnologia associada a um projeto/estudo de caso.
 */
@Entity
@Table(name = "project_tags")
public class ProjectTag {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "project_id", nullable = false)
    private Project project;

    @Column(name = "name", nullable = false, length = 60)
    private String name;

    @Column(name = "display_order", nullable = false)
    private int displayOrder;

    protected ProjectTag() {
        // Requerido pelo Hibernate ORM
    }

    public static ProjectTag create(Project project, String name, int displayOrder) {
        ProjectTag tag = new ProjectTag();
        tag.id = UUID.randomUUID();
        tag.project = project;
        tag.name = name.trim();
        tag.displayOrder = displayOrder;
        return tag;
    }

    public UUID getId() { return id; }
    public Project getProject() { return project; }
    public String getName() { return name; }
    public int getDisplayOrder() { return displayOrder; }
}
