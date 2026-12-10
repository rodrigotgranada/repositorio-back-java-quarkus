package dev.portfolio.api.modules.auth;

import dev.portfolio.api.common.security.PasswordHasher;
import io.quarkus.runtime.StartupEvent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.jboss.logging.Logger;

import java.util.Optional;

/**
 * Semeia o usuario administrador inicial quando habilitado e a tabela estiver vazia.
 */
@ApplicationScoped
public class AdminBootstrapInitializer {

    private static final Logger LOG = Logger.getLogger(AdminBootstrapInitializer.class);
    private static final String ADMIN_ROLE = "ADMIN";

    @Inject
    AdminUserRepository repository;

    @Inject
    PasswordHasher passwordHasher;

    @ConfigProperty(name = "portfolio.admin.bootstrap.enabled", defaultValue = "false")
    boolean bootstrapEnabled;

    @ConfigProperty(name = "portfolio.admin.bootstrap.email")
    Optional<String> bootstrapEmail;

    @ConfigProperty(name = "portfolio.admin.bootstrap.name", defaultValue = "Administrador")
    String bootstrapName;

    @ConfigProperty(name = "portfolio.admin.bootstrap.password")
    Optional<String> bootstrapPassword;

    @Transactional
    void onStart(@Observes StartupEvent event) {
        if (!bootstrapEnabled) {
            return;
        }
        if (repository.count() > 0) {
            return;
        }
        String email = bootstrapEmail.map(String::trim).orElse("");
        String password = bootstrapPassword.orElse("");
        if (email.isBlank() || password.isBlank()) {
            LOG.warn("Admin bootstrap enabled, but email or password is blank; skipping seed.");
            return;
        }

        String hash = passwordHasher.hash(password);
        AdminUser admin = AdminUser.create(email, bootstrapName, hash, ADMIN_ROLE);
        repository.persist(admin);
        LOG.infof("Initial admin user seeded for email=%s", admin.getEmail());
    }
}
