package dev.portfolio.api.modules.profile;

import dev.portfolio.api.modules.profile.dto.ProfileResponse;
import dev.portfolio.api.modules.profile.dto.UpsertProfileRequest;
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
 * Endpoints administrativos para gerenciar o perfil profissional e curriculo.
 */
@Path("/admin/profile")
@RolesAllowed("ADMIN")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Tag(name = "Admin Profile", description = "Gestao do perfil e curriculo PDF")
@SecurityRequirement(name = "BearerAuth")
public class AdminProfileResource {

    @Inject
    ProfileService profileService;

    @GET
    @Operation(summary = "Busca o perfil atual para edicao administrativa")
    public ProfileResponse getProfile() {
        return profileService.getAdminProfile();
    }

    @PUT
    @Operation(summary = "Cria ou atualiza o perfil profissional e invalida cache publico")
    public ProfileResponse upsertProfile(@Valid UpsertProfileRequest request) {
        return profileService.upsertProfile(request);
    }
}
