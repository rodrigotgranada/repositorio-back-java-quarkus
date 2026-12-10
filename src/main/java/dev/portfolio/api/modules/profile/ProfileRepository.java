package dev.portfolio.api.modules.profile;

import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.Optional;
import java.util.UUID;

/**
 * Repositorio Panache para leitura sem N+1 e persistencia de {@link DeveloperProfile}.
 */
@ApplicationScoped
public class ProfileRepository implements PanacheRepositoryBase<DeveloperProfile, UUID> {

    public Optional<DeveloperProfile> findCurrentWithStacks() {
        return find("SELECT DISTINCT p FROM DeveloperProfile p LEFT JOIN FETCH p.stacks")
                .firstResultOptional();
    }
}
