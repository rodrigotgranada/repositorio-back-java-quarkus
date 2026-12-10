package dev.portfolio.api.modules.settings;

import dev.portfolio.api.common.util.TextSanitizer;
import io.quarkus.runtime.StartupEvent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.util.Optional;

/**
 * Semeia a linha inicial de {@link AppSettings} caso ainda nao exista no banco.
 */
@ApplicationScoped
public class AppSettingsBootstrapInitializer {

    @Inject
    AppSettingsRepository repository;

    @ConfigProperty(name = "portfolio.email.enabled", defaultValue = "false")
    boolean emailEnabled;

    @ConfigProperty(name = "portfolio.email.from", defaultValue = "Portfolio <onboarding@resend.dev>")
    String emailFrom;

    @ConfigProperty(name = "portfolio.email.to")
    Optional<String> emailTo;

    @ConfigProperty(name = "portfolio.storage.provider", defaultValue = "local")
    String storageProvider;

    @ConfigProperty(name = "portfolio.storage.firebase.bucket")
    Optional<String> firebaseBucket;

    @ConfigProperty(name = "portfolio.storage.firebase.folder", defaultValue = "portfolio")
    String firebaseFolder;

    @ConfigProperty(name = "portfolio.storage.public-base-url", defaultValue = "/public/media")
    String storagePublicBaseUrl;

    @Transactional
    void onStart(@Observes StartupEvent event) {
        if (repository.count() > 0) {
            return;
        }

        AppSettings defaults = AppSettings.createDefault(
                emailEnabled,
                emailFrom,
                emailTo.map(TextSanitizer::normalizeEmail).orElse(null),
                storageProvider,
                firebaseBucket.map(TextSanitizer::trimToNull).orElse(null),
                firebaseFolder,
                storagePublicBaseUrl
        );
        repository.persist(defaults);
    }
}
