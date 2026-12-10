package dev.portfolio.api.modules.experience;

import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repositorio Panache para experiencias ativas ordenadas na linha do tempo.
 */
@ApplicationScoped
public class ExperienceRepository implements PanacheRepositoryBase<Experience, UUID> {

    public List<Experience> findAllActiveOrdered() {
        return find("deleted = false ORDER BY displayOrder ASC, startDate DESC").list();
    }

    public Optional<Experience> findActiveById(UUID id) {
        if (id == null) {
            return Optional.empty();
        }
        return find("id = ?1 and deleted = false", id).firstResultOptional();
    }
}
