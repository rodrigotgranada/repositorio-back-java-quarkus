package dev.portfolio.api;

import dev.portfolio.api.common.config.RuntimeSettings;
import dev.portfolio.api.common.config.RuntimeSettingsProvider;
import dev.portfolio.api.common.config.StartupIntegrationsLogger;
import dev.portfolio.api.common.storage.FirebaseAccessTokenProvider;
import io.quarkus.runtime.StartupEvent;
import org.junit.jupiter.api.Test;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class StartupIntegrationsLoggerTest {

    @Test
    void shouldReportConnectedStatusesWhenAllIntegrationsReady() throws Exception {
        DataSource ds = mock(DataSource.class);
        Connection conn = mock(Connection.class);
        when(ds.getConnection()).thenReturn(conn);
        when(conn.isValid(3)).thenReturn(true);

        FirebaseAccessTokenProvider tokenProvider = mock(FirebaseAccessTokenProvider.class);
        when(tokenProvider.getAccessToken()).thenReturn("ya29.ok");

        RuntimeSettings settings = new RuntimeSettings(
                true,
                "Portfolio <onboarding@resend.dev>",
                "rodrigotgranada@gmail.com",
                "firebase",
                "rodrigo-granada.appspot.com",
                "portfolio",
                "/public/media",
                true,
                true,
                true,
                true,
                true
        );
        RuntimeSettingsProvider settingsProvider = () -> settings;

        StartupIntegrationsLogger logger = buildLogger(ds, settingsProvider, tokenProvider, Optional.of("re_test"));

        assertTrue(logger.checkDatabaseStatus().startsWith("CONECTADO"));
        assertTrue(logger.checkResendStatus(settings).startsWith("CONECTADO"));
        assertTrue(logger.checkStorageStatus(settings).startsWith("CONECTADO"));
        assertDoesNotThrow(() -> logger.onStart(new StartupEvent()));
    }

    @Test
    void shouldReportFallbackAndMissingKeyGracefullyWithoutThrowing() throws Exception {
        DataSource ds = mock(DataSource.class);
        when(ds.getConnection()).thenThrow(new SQLException("offline"));

        FirebaseAccessTokenProvider tokenProvider = mock(FirebaseAccessTokenProvider.class);
        RuntimeSettings settings = new RuntimeSettings(
                true,
                "Portfolio <onboarding@resend.dev>",
                "rodrigotgranada@gmail.com",
                "local",
                null,
                "portfolio",
                "/public/media",
                true,
                true,
                true,
                true,
                true
        );

        StartupIntegrationsLogger logger = buildLogger(ds, () -> settings, tokenProvider, Optional.empty());

        assertTrue(logger.checkDatabaseStatus().startsWith("ERRO"));
        assertTrue(logger.checkResendStatus(settings).startsWith("ALERTA"));
        assertTrue(logger.checkStorageStatus(settings).startsWith("LOCAL_FALLBACK"));
        assertDoesNotThrow(() -> logger.onStart(new StartupEvent()));
    }

    private StartupIntegrationsLogger buildLogger(
            DataSource ds,
            RuntimeSettingsProvider settingsProvider,
            FirebaseAccessTokenProvider tokenProvider,
            Optional<String> resendKey
    ) throws Exception {
        StartupIntegrationsLogger logger = new StartupIntegrationsLogger();
        setField(logger, "dataSource", ds);
        setField(logger, "settingsProvider", settingsProvider);
        setField(logger, "firebaseTokenProvider", tokenProvider);
        setField(logger, "resendApiKey", resendKey);
        setField(logger, "corsOrigins", "https://rodrigo-granada.vercel.app");
        return logger;
    }

    private void setField(Object target, String name, Object value) throws ReflectiveOperationException {
        var field = target.getClass().getDeclaredField(name);
        field.setAccessible(true);
        field.set(target, value);
    }
}
