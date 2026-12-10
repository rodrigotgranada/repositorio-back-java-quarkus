package dev.portfolio.api.modules.profile;

import dev.portfolio.api.modules.profile.dto.ProfileResponse;
import jakarta.annotation.security.PermitAll;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

/**
 * Endpoint publico de leitura do perfil profissional e links.
 */
@Path("/public/profile")
@Produces(MediaType.APPLICATION_JSON)
@Tag(name = "Public Profile", description = "Dados publicos do desenvolvedor")
public class PublicProfileResource {

    @Inject
    ProfileService profileService;

    @GET
    @PermitAll
    @Operation(summary = "Retorna o perfil profissional publico (cacheado)")
    public ProfileResponse getProfile() {
        return profileService.getPublicProfile();
    }
}
