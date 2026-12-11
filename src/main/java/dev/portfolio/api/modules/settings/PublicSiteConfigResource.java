package dev.portfolio.api.modules.settings;

import dev.portfolio.api.modules.settings.dto.PublicSiteConfigResponse;
import jakarta.annotation.security.PermitAll;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

/**
 * Endpoint publico com os modulos habilitados no portfolio.
 */
@Path("/public/site-config")
@Produces(MediaType.APPLICATION_JSON)
@Tag(name = "Public Site Config", description = "Modulos ativos do portfolio")
public class PublicSiteConfigResource {

    @Inject
    AppSettingsService settingsService;

    @GET
    @PermitAll
    @Operation(summary = "Retorna quais modulos publicos estao ativos")
    public PublicSiteConfigResponse getSiteConfig() {
        return settingsService.getPublicSiteConfig();
    }
}
