package dev.portfolio.api.modules.auth;

import dev.portfolio.api.modules.auth.dto.AdminProfileDto;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.jwt.JsonWebToken;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.security.SecurityRequirement;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

/**
 * Endpoints protegidos da conta administrativa.
 */
@Path("/admin")
@RolesAllowed("ADMIN")
@Produces(MediaType.APPLICATION_JSON)
@Tag(name = "Admin Auth", description = "Dados do administrador autenticado")
@SecurityRequirement(name = "BearerAuth")
public class AdminAccountResource {

    @Inject
    AuthService authService;

    @Inject
    JsonWebToken jwt;

    @GET
    @Path("/me")
    @Operation(summary = "Retorna dados do administrador autenticado")
    public AdminProfileDto me() {
        return authService.getAuthenticatedAdmin(jwt.getName());
    }
}
