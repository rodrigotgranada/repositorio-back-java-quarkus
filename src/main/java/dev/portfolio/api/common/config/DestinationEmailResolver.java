package dev.portfolio.api.common.config;

import dev.portfolio.api.common.util.TextSanitizer;
import jakarta.enterprise.inject.Instance;

/**
 * Resolve o e-mail destinatario efetivo combinando app_settings e fallback do perfil.
 */
public final class DestinationEmailResolver {

    private DestinationEmailResolver() {
    }

    public static String resolve(
            RuntimeSettings settings,
            Instance<ContactDestinationFallbackProvider> fallbackProvider
    ) {
        if (settings != null) {
            String configured = TextSanitizer.trimToNull(settings.emailTo());
            if (configured != null) {
                return configured;
            }
        }
        if (fallbackProvider != null && fallbackProvider.isResolvable()) {
            return fallbackProvider.get().findProfileContactEmail()
                    .map(TextSanitizer::trimToNull)
                    .orElse("");
        }
        return "";
    }
}
