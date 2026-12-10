package dev.portfolio.api.modules.auth;

import dev.portfolio.api.common.exception.UnauthorizedException;
import dev.portfolio.api.common.security.JwtIssuerService;
import dev.portfolio.api.common.security.PasswordHasher;
import dev.portfolio.api.modules.auth.dto.AdminProfileDto;
import dev.portfolio.api.modules.auth.dto.LoginRequest;
import dev.portfolio.api.modules.auth.dto.LoginResponse;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

/**
 * Regras de autenticacao e emissao de JWT administrativo.
 */
@ApplicationScoped
public class AuthService {

    private static final String BEARER_TYPE = "Bearer";

    @Inject
    AdminUserRepository repository;

    @Inject
    PasswordHasher passwordHasher;

    @Inject
    JwtIssuerService jwtIssuerService;

    public LoginResponse login(LoginRequest request) {
        AdminUser user = repository.findByEmail(request.email())
                .orElseThrow(() -> new UnauthorizedException("Invalid email or password."));

        if (!passwordHasher.verify(request.password(), user.getPasswordHash())) {
            throw new UnauthorizedException("Invalid email or password.");
        }

        JwtIssuerService.IssuedToken issued = jwtIssuerService.issueAdminToken(
                user.getId(),
                user.getEmail(),
                user.getName(),
                user.getRole()
        );

        return new LoginResponse(
                issued.accessToken(),
                BEARER_TYPE,
                issued.expiresAt(),
                issued.expiresInSeconds(),
                toProfileDto(user)
        );
    }

    public AdminProfileDto getAuthenticatedAdmin(String email) {
        AdminUser user = repository.findByEmail(email)
                .orElseThrow(() -> new UnauthorizedException("Authenticated admin account not found."));
        return toProfileDto(user);
    }

    private AdminProfileDto toProfileDto(AdminUser user) {
        return new AdminProfileDto(
                user.getId(),
                user.getEmail(),
                user.getName(),
                user.getRole()
        );
    }
}
