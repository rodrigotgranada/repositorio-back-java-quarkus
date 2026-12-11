package dev.portfolio.api.modules.settings;

import dev.portfolio.api.common.config.RuntimeSettings;
import dev.portfolio.api.common.config.RuntimeSettingsProvider;
import dev.portfolio.api.common.email.EmailNotificationService;
import dev.portfolio.api.common.email.TestEmailResult;
import dev.portfolio.api.common.exception.NotFoundException;
import dev.portfolio.api.modules.settings.dto.AppSettingsResponse;
import dev.portfolio.api.modules.settings.dto.PublicSiteConfigResponse;
import dev.portfolio.api.modules.settings.dto.UpdateAppSettingsRequest;
import io.quarkus.cache.CacheInvalidateAll;
import io.quarkus.cache.CacheResult;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

/**
 * Regras de negocio e cache em memoria das configuracoes operacionais e modulos ativos.
 */
@ApplicationScoped
public class AppSettingsService implements RuntimeSettingsProvider {

    @Inject
    AppSettingsRepository repository;

    @Inject
    AppSettingsMapper mapper;

    @Inject
    EmailNotificationService emailNotificationService;

    @CacheResult(cacheName = "app-settings")
    public AppSettingsResponse getSettings() {
        AppSettings entity = repository.findSingleton()
                .orElseThrow(() -> new NotFoundException("Application settings not initialized."));
        return mapper.toResponse(entity);
    }

    @CacheResult(cacheName = "public-site-config")
    public PublicSiteConfigResponse getPublicSiteConfig() {
        return mapper.toPublicConfig(getSettings());
    }

    @Override
    public RuntimeSettings current() {
        return mapper.toRuntime(getSettings());
    }

    @Transactional
    @CacheInvalidateAll(cacheName = "app-settings")
    @CacheInvalidateAll(cacheName = "public-site-config")
    @CacheInvalidateAll(cacheName = "public-projects")
    @CacheInvalidateAll(cacheName = "public-case-study")
    @CacheInvalidateAll(cacheName = "public-experiences")
    public AppSettingsResponse updateSettings(UpdateAppSettingsRequest request) {
        AppSettings entity = repository.findSingleton()
                .orElseThrow(() -> new NotFoundException("Application settings not initialized."));
        mapper.applyRequest(entity, request);
        return mapper.toResponse(entity);
    }

    public TestEmailResult testEmailDelivery() {
        return emailNotificationService.sendTestEmail();
    }
}
