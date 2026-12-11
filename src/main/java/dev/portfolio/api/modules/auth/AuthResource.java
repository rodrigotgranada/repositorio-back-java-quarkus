package dev.portfolio.api.modules.auth;

import dev.portfolio.api.modules.auth.dto.GoogleLoginRequest;
import dev.portfolio.api.modules.auth.dto.LoginRequest;
import dev.portfolio.api.modules.auth.dto.LoginResponse;
import jakarta.annotation.security.PermitAll;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

/**
 * Endpoints publicos de autenticacao (e-mail/senha e Google Firebase Auth).
 */
@Path("/auth")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Tag(name = "Auth", description = "Autenticacao administrativa via JWT")
public class AuthResource {

    @Inject
    AuthService authService;

    @POST
    @Path("/login")
    @PermitAll
    @Operation(summary = "Autentica administrador por e-mail/senha e retorna JWT Bearer")
    public LoginResponse login(@Valid LoginRequest request) {
        return authService.login(request);
    }

    @POST
    @Path("/google")
    @PermitAll
    @Operation(summary = "Autentica administrador via Google Firebase ID Token na allowlist e retorna JWT Bearer")
    public LoginResponse loginWithGoogle(@Valid GoogleLoginRequest request) {
        return authService.loginWithGoogle(request);
    }
}
