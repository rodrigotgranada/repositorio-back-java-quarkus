package dev.portfolio.api.modules.project;

import dev.portfolio.api.common.util.TextSanitizer;
import dev.portfolio.api.modules.project.dto.ProjectDetailResponse;
import dev.portfolio.api.modules.project.dto.ProjectSummaryResponse;
import jakarta.annotation.security.PermitAll;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import java.util.List;

/**
 * Endpoints publicos para listagem de projetos e leitura de estudos de caso.
 */
@Path("/public/projects")
@Produces(MediaType.APPLICATION_JSON)
@Tag(name = "Public Projects", description = "Vitrine publica de projetos e estudos de caso")
public class PublicProjectResource {

    @Inject
    ProjectService projectService;

    @GET
    @PermitAll
    @Operation(summary = "Lista projetos publicados com filtro opcional por tecnologia")
    public List<ProjectSummaryResponse> list(@QueryParam("tag") String tag) {
        return projectService.listPublic(TextSanitizer.trimToNull(tag));
    }

    @GET
    @Path("/{slug}")
    @PermitAll
    @Operation(summary = "Retorna detalhes completos do estudo de caso por slug")
    public ProjectDetailResponse getBySlug(@PathParam("slug") String slug) {
        return projectService.getPublicBySlug(slug);
    }
}
