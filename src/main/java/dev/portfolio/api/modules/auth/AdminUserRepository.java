package dev.portfolio.api.modules.auth;

import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

/**
 * Repositorio Panache para operacoes de leitura e persistencia de {@link AdminUser}.
 */
@ApplicationScoped
public class AdminUserRepository implements PanacheRepositoryBase<AdminUser, UUID> {

    public Optional<AdminUser> findByEmail(String email) {
        if (email == null || email.isBlank()) {
            return Optional.empty();
        }
        String normalized = email.trim().toLowerCase(Locale.ROOT);
        return find("email", normalized).firstResultOptional();
    }
}
