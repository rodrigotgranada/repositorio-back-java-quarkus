package dev.portfolio.api.common.config;

import java.util.Optional;

/**
 * Contrato de inversao de dependencia para fornecer o e-mail publico do perfil
 * como fallback quando o destinatario de notificacoes nao estiver definido em app_settings.
 */
public interface ContactDestinationFallbackProvider {

    Optional<String> findProfileContactEmail();
}
