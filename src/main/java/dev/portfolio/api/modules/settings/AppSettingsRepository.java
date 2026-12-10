package dev.portfolio.api.modules.settings;

import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.Optional;
import java.util.UUID;

/**
 * Repositorio Panache para leitura e atualizacao das configuracoes da aplicacao.
 */
@ApplicationScoped
public class AppSettingsRepository implements PanacheRepositoryBase<AppSettings, UUID> {

    public Optional<AppSettings> findSingleton() {
        return findAll().firstResultOptional();
    }
}
