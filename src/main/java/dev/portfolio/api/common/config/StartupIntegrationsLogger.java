package dev.portfolio.api.common.config;

import dev.portfolio.api.common.storage.FirebaseAccessTokenProvider;
import io.quarkus.runtime.StartupEvent;
import jakarta.annotation.Priority;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.enterprise.inject.Instance;
import jakarta.inject.Inject;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.jboss.logging.Logger;

import javax.sql.DataSource;
import java.sql.Connection;
import java.util.Locale;
import java.util.Optional;

/**
 * Registra no log de inicializacao o status das integracoes essenciais
 * (PostgreSQL, Resend e Storage) sem expor segredos.
 */
@ApplicationScoped
public class StartupIntegrationsLogger {

    private static final Logger LOG = Logger.getLogger(StartupIntegrationsLogger.class);

    @Inject
    DataSource dataSource;

    @Inject
    RuntimeSettingsProvider settingsProvider;

    @Inject
    FirebaseAccessTokenProvider firebaseTokenProvider;

    @Inject
    Instance<ContactDestinationFallbackProvider> destinationFallbackProvider;

    @ConfigProperty(name = "portfolio.email.resend.api-key")
    Optional<String> resendApiKey;

    @ConfigProperty(name = "quarkus.http.cors.origins", defaultValue = "")
    String corsOrigins;

    public void onStart(@Observes @Priority(5000) StartupEvent event) {
        String dbStatus = checkDatabaseStatus();
        RuntimeSettings settings = loadSettingsSafely();
        String resendStatus = checkResendStatus(settings);
        String storageStatus = checkStorageStatus(settings);

        LOG.info("============================================================");
        LOG.infof("[STARTUP] PostgreSQL : %s", dbStatus);
        LOG.infof("[STARTUP] Resend     : %s", resendStatus);
        LOG.infof("[STARTUP] Storage    : %s", storageStatus);
        LOG.infof("[STARTUP] CORS       : %s", corsOrigins);
        LOG.info("============================================================");
    }

    public String checkDatabaseStatus() {
        try (Connection conn = dataSource.getConnection()) {
            boolean valid = conn.isValid(3);
            return valid ? "CONECTADO (PostgreSQL OK)" : "FALHA (Conexao invalida)";
        } catch (Exception ex) {
            return "ERRO (" + ex.getClass().getSimpleName() + ")";
        }
    }

    public String checkResendStatus(RuntimeSettings settings) {
        if (settings == null) {
            return "INDISPONIVEL (settings nao carregadas)";
        }
        if (!settings.emailEnabled()) {
            return "DESABILITADO (emailEnabled=false)";
        }
        boolean hasKey = resendApiKey.map(String::trim).filter(s -> !s.isBlank()).isPresent();
        if (!hasKey) {
            return "ALERTA (RESEND_API_KEY ausente)";
        }
        String to = DestinationEmailResolver.resolve(settings, destinationFallbackProvider);
        if (to.isBlank()) {
            return "ALERTA (destino de e-mail nao configurado)";
        }
        return "CONECTADO (destino=" + to + ")";
    }

    public String checkStorageStatus(RuntimeSettings settings) {
        if (settings == null) {
            return "INDISPONIVEL (settings nao carregadas)";
        }
        String provider = settings.storageProvider() != null
                ? settings.storageProvider().trim().toLowerCase(Locale.ROOT)
                : "local";
        if (!"firebase".equals(provider)) {
            return "LOCAL_FALLBACK (provider=" + provider + ")";
        }
        return verifyFirebaseConnection(settings.firebaseBucket());
    }

    private RuntimeSettings loadSettingsSafely() {
        try {
            return settingsProvider.current();
        } catch (Exception ex) {
            LOG.warnf("Nao foi possivel carregar app_settings no startup: %s", ex.getMessage());
            return null;
        }
    }

    private String verifyFirebaseConnection(String bucket) {
        if (bucket == null || bucket.isBlank()) {
            return "ALERTA (firebaseBucket nao configurado)";
        }
        try {
            firebaseTokenProvider.getAccessToken();
            return "CONECTADO (Firebase bucket=" + bucket + ")";
        } catch (Exception ex) {
            return "ERRO Firebase (" + ex.getMessage() + ")";
        }
    }
}
