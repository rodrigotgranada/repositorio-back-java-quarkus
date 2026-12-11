package dev.portfolio.api.modules.settings.dto;

/**
 * Configuracao publica de modulos ativos exibida para navegacao e controle de rotas.
 */
public record PublicSiteConfigResponse(
        boolean projectsEnabled,
        boolean aboutEnabled,
        boolean experiencesEnabled,
        boolean contactEnabled,
        boolean adminLinkEnabled
) {
}
