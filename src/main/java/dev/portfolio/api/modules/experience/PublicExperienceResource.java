package dev.portfolio.api.modules.experience;

import dev.portfolio.api.modules.experience.dto.ExperienceResponse;
import jakarta.annotation.security.PermitAll;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import java.util.List;

/**
 * Endpoint publico da linha do tempo profissional/academica.
 */
@Path("/public/experiences")
@Produces(MediaType.APPLICATION_JSON)
@Tag(name = "Public Experiences", description = "Linha do tempo profissional e academica")
public class PublicExperienceResource {

    @Inject
    ExperienceService experienceService;

    @GET
    @PermitAll
    @Operation(summary = "Lista experiencias ordenadas para exibicao publica")
    public List<ExperienceResponse> listPublic() {
        return experienceService.listPublic();
    }
}
