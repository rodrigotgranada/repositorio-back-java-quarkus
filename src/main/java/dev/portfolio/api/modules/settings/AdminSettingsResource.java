package dev.portfolio.api.modules.settings;

import dev.portfolio.api.modules.settings.dto.AppSettingsResponse;
import dev.portfolio.api.modules.settings.dto.UpdateAppSettingsRequest;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.security.SecurityRequirement;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

/**
 * Endpoints administrativos para ajuste dinamico de configuracoes operacionais.
 */
@Path("/admin/settings")
@RolesAllowed("ADMIN")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Tag(name = "Admin Settings", description = "Configuracoes operacionais persistidas no PostgreSQL")
@SecurityRequirement(name = "BearerAuth")
public class AdminSettingsResource {

    @Inject
    AppSettingsService settingsService;

    @GET
    @Operation(summary = "Busca as configuracoes operacionais atuais")
    public AppSettingsResponse getSettings() {
        return settingsService.getSettings();
    }

    @PUT
    @Operation(summary = "Atualiza configuracoes operacionais sem reiniciar a aplicacao")
    public AppSettingsResponse updateSettings(@Valid UpdateAppSettingsRequest request) {
        return settingsService.updateSettings(request);
    }
}
