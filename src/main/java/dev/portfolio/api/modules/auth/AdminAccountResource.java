package dev.portfolio.api.modules.auth;

import dev.portfolio.api.modules.auth.dto.AdminProfileDto;
import dev.portfolio.api.modules.auth.dto.LoginResponse;
import dev.portfolio.api.modules.auth.dto.UpdateAdminPasswordRequest;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.jwt.JsonWebToken;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.security.SecurityRequirement;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;
import org.jboss.resteasy.reactive.RestResponse;

/**
 * Endpoints protegidos da conta administrativa.
 */
@Path("/admin")
@RolesAllowed("ADMIN")
@Produces(MediaType.APPLICATION_JSON)
@Tag(name = "Admin Auth", description = "Dados e seguranca da conta do administrador autenticado")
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

    @POST
    @Path("/account/refresh")
    @Operation(summary = "Renova silenciosamente o JWT administrativo sem exigir novo login")
    public LoginResponse refresh() {
        return authService.refreshSession(jwt.getName());
    }

    @PUT
    @Path("/account/password")
    @Consumes(MediaType.APPLICATION_JSON)
    @Operation(summary = "Define ou altera a senha alternativa da conta autenticada")
    public RestResponse<Void> updatePassword(@Valid UpdateAdminPasswordRequest request) {
        authService.updatePassword(jwt.getName(), request);
        return RestResponse.noContent();
    }
}
