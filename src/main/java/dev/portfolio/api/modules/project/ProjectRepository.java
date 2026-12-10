package dev.portfolio.api.modules.project;

import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repositorio Panache para consultas de {@link Project}.
 */
@ApplicationScoped
public class ProjectRepository implements PanacheRepositoryBase<Project, UUID> {

    public List<Project> findPublishedOrdered() {
        return find("deleted = false and published = true ORDER BY featured DESC, displayOrder ASC, createdAt DESC")
                .list();
    }

    public List<Project> findAllActiveOrdered() {
        return find("deleted = false ORDER BY featured DESC, displayOrder ASC, createdAt DESC")
                .list();
    }

    public Optional<Project> findActiveById(UUID id) {
        if (id == null) {
            return Optional.empty();
        }
        return find("id = ?1 and deleted = false", id).firstResultOptional();
    }

    public Optional<Project> findPublishedBySlug(String slug) {
        if (slug == null || slug.isBlank()) {
            return Optional.empty();
        }
        return find("slug = ?1 and deleted = false and published = true", slug.trim()).firstResultOptional();
    }

    public boolean existsActiveSlugExcludingId(String slug, UUID excludeId) {
        if (excludeId == null) {
            return count("slug = ?1", slug) > 0;
        }
        return count("slug = ?1 and id <> ?2", slug, excludeId) > 0;
    }
}
