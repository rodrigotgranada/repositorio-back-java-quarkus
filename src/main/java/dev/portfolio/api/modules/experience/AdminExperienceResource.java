package dev.portfolio.api.modules.experience;

import dev.portfolio.api.modules.experience.dto.ExperienceResponse;
import dev.portfolio.api.modules.experience.dto.UpsertExperienceRequest;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.security.SecurityRequirement;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;
import org.jboss.resteasy.reactive.RestResponse;

import java.util.List;
import java.util.UUID;

/**
 * Endpoints administrativos para CRUD de experiencias.
 */
@Path("/admin/experiences")
@RolesAllowed("ADMIN")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Tag(name = "Admin Experiences", description = "CRUD de experiencias profissionais e academicas")
@SecurityRequirement(name = "BearerAuth")
public class AdminExperienceResource {

    @Inject
    ExperienceService experienceService;

    @GET
    @Operation(summary = "Lista experiencias ativas no painel admin")
    public List<ExperienceResponse> listAll() {
        return experienceService.listAdmin();
    }

    @POST
    @Operation(summary = "Cria nova experiencia")
    public RestResponse<ExperienceResponse> create(@Valid UpsertExperienceRequest request) {
        return RestResponse.status(RestResponse.Status.CREATED, experienceService.create(request));
    }

    @PUT
    @Path("/{id}")
    @Operation(summary = "Atualiza experiencia existente")
    public ExperienceResponse update(@PathParam("id") UUID id, @Valid UpsertExperienceRequest request) {
        return experienceService.update(id, request);
    }

    @DELETE
    @Path("/{id}")
    @Operation(summary = "Remove experiencia (soft-delete)")
    public RestResponse<Void> delete(@PathParam("id") UUID id) {
        experienceService.delete(id);
        return RestResponse.noContent();
    }
}
