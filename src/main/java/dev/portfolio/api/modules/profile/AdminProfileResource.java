package dev.portfolio.api.modules.profile;

import dev.portfolio.api.modules.profile.dto.ProfileResponse;
import dev.portfolio.api.modules.profile.dto.UpdateProfileBasicRequest;
import dev.portfolio.api.modules.profile.dto.UpdateProfileChannelsRequest;
import dev.portfolio.api.modules.profile.dto.UpdateProfileMediaRequest;
import dev.portfolio.api.modules.profile.dto.UpdateProfileStacksRequest;
import dev.portfolio.api.modules.profile.dto.UpsertProfileRequest;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PATCH;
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
    @Operation(summary = "Cria ou atualiza o perfil profissional completo e invalida cache publico")
    public ProfileResponse upsertProfile(@Valid UpsertProfileRequest request) {
        return profileService.upsertProfile(request);
    }

    @PATCH
    @Path("/basic")
    @Operation(summary = "Atualiza apenas dados basicos e apresentacao do perfil")
    public ProfileResponse updateBasicInfo(@Valid UpdateProfileBasicRequest request) {
        return profileService.updateBasicInfo(request);
    }

    @PATCH
    @Path("/channels")
    @Operation(summary = "Atualiza apenas e-mail publico e redes sociais do perfil")
    public ProfileResponse updateChannels(@Valid UpdateProfileChannelsRequest request) {
        return profileService.updateChannels(request);
    }

    @PATCH
    @Path("/media")
    @Operation(summary = "Atualiza apenas URLs de avatar e curriculo PDF")
    public ProfileResponse updateMedia(@Valid UpdateProfileMediaRequest request) {
        return profileService.updateMedia(request);
    }

    @PATCH
    @Path("/stacks")
    @Operation(summary = "Atualiza apenas a lista de tecnologias do perfil")
    public ProfileResponse updateStacks(@Valid UpdateProfileStacksRequest request) {
        return profileService.updateStacks(request);
    }
}
