package dev.portfolio.api.common.config;

/**
 * Contrato de inversao de dependencia para leitura das configuracoes operacionais.
 */
public interface RuntimeSettingsProvider {

    RuntimeSettings current();
}
