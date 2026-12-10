package dev.portfolio.api.modules.project;

import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Repositorio Panache para busca em lote de midias da galeria sem N+1.
 */
@ApplicationScoped
public class ProjectMediaRepository implements PanacheRepositoryBase<ProjectMedia, UUID> {

    public Map<UUID, List<ProjectMedia>> findGroupedByProjectIds(List<UUID> projectIds) {
        if (projectIds == null || projectIds.isEmpty()) {
            return Map.of();
        }
        List<ProjectMedia> rows = find("project.id in ?1 ORDER BY displayOrder ASC", projectIds).list();
        return rows.stream().collect(Collectors.groupingBy(media -> media.getProject().getId()));
    }
}
