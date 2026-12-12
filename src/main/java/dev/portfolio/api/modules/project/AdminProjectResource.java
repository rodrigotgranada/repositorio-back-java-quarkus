package dev.portfolio.api.modules.project;

import dev.portfolio.api.modules.project.dto.ProjectDetailResponse;
import dev.portfolio.api.modules.project.dto.ProjectSummaryResponse;
import dev.portfolio.api.modules.project.dto.ReorderProjectsRequest;
import dev.portfolio.api.modules.project.dto.UpsertProjectRequest;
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
 * Endpoints administrativos para gestao de projetos e estudos de caso.
 */
@Path("/admin/projects")
@RolesAllowed("ADMIN")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Tag(name = "Admin Projects", description = "CRUD administrativo de projetos e estudos de caso")
@SecurityRequirement(name = "BearerAuth")
public class AdminProjectResource {

    @Inject
    ProjectService projectService;

    @GET
    @Operation(summary = "Lista todos os projetos ativos no painel administrativo")
    public List<ProjectSummaryResponse> listAll() {
        return projectService.listAdmin();
    }

    @GET
    @Path("/{id}")
    @Operation(summary = "Busca projeto completo por ID")
    public ProjectDetailResponse getById(@PathParam("id") UUID id) {
        return projectService.getAdminById(id);
    }

    @POST
    @Operation(summary = "Cria novo projeto/estudo de caso e invalida caches publicos")
    public RestResponse<ProjectDetailResponse> create(@Valid UpsertProjectRequest request) {
        return RestResponse.status(RestResponse.Status.CREATED, projectService.create(request));
    }

    @PUT
    @Path("/{id}")
    @Operation(summary = "Atualiza projeto existente e invalida caches publicos")
    public ProjectDetailResponse update(@PathParam("id") UUID id, @Valid UpsertProjectRequest request) {
        return projectService.update(id, request);
    }

    @PUT
    @Path("/reorder")
    @Operation(summary = "Reordena todos os projetos ativos e invalida caches publicos")
    public List<ProjectSummaryResponse> reorder(@Valid ReorderProjectsRequest request) {
        return projectService.reorder(request);
    }

    @DELETE
    @Path("/{id}")
    @Operation(summary = "Remove projeto (soft-delete) e invalida caches publicos")
    public RestResponse<Void> delete(@PathParam("id") UUID id) {
        projectService.delete(id);
        return RestResponse.noContent();
    }
}
