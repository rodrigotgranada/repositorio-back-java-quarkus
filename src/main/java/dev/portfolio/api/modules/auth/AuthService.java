package dev.portfolio.api.modules.auth;

import dev.portfolio.api.common.exception.UnauthorizedException;
import dev.portfolio.api.common.security.JwtIssuerService;
import dev.portfolio.api.common.security.PasswordHasher;
import dev.portfolio.api.common.util.TextSanitizer;
import dev.portfolio.api.modules.auth.dto.AdminProfileDto;
import dev.portfolio.api.modules.auth.dto.GoogleLoginRequest;
import dev.portfolio.api.modules.auth.dto.LoginRequest;
import dev.portfolio.api.modules.auth.dto.LoginResponse;
import dev.portfolio.api.modules.auth.dto.UpdateAdminPasswordRequest;
import io.quarkus.security.ForbiddenException;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.util.Arrays;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Regras de autenticacao e emissao de JWT administrativo (senha e Google Firebase).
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

    @Inject
    FirebaseIdTokenVerifier firebaseIdTokenVerifier;

    @Inject
    AdminAccountProvisioner accountProvisioner;

    @ConfigProperty(name = "portfolio.auth.google.enabled", defaultValue = "true")
    boolean googleAuthEnabled;

    @ConfigProperty(name = "portfolio.auth.google.allowed-emails", defaultValue = "")
    String allowedGoogleEmailsRaw;

    public LoginResponse login(LoginRequest request) {
        AdminUser user = repository.findByEmail(request.email())
                .orElseThrow(() -> new UnauthorizedException("Invalid email or password."));

        if (!passwordHasher.verify(request.password(), user.getPasswordHash())) {
            throw new UnauthorizedException("Invalid email or password.");
        }

        AdminProfileDto profile = toProfileDto(user);
        return issueLoginResponse(profile);
    }

    public LoginResponse loginWithGoogle(GoogleLoginRequest request) {
        if (!googleAuthEnabled) {
            throw new UnauthorizedException("Google authentication is currently disabled.");
        }

        FirebaseIdTokenVerifier.VerifiedGoogleIdentity identity = firebaseIdTokenVerifier.verify(request.idToken());
        String normalizedEmail = TextSanitizer.normalizeEmail(identity.email());
        Set<String> allowedEmails = parseAllowedEmails(allowedGoogleEmailsRaw);

        if (normalizedEmail == null || !allowedEmails.contains(normalizedEmail)) {
            throw new ForbiddenException("Google account is not authorized for administration.");
        }

        AdminProfileDto profile = accountProvisioner.findOrCreateGoogleAdmin(normalizedEmail, identity.name());
        return issueLoginResponse(profile);
    }

    public AdminProfileDto getAuthenticatedAdmin(String email) {
        AdminUser user = repository.findByEmail(email)
                .orElseThrow(() -> new UnauthorizedException("Authenticated admin account not found."));
        return toProfileDto(user);
    }

    public LoginResponse refreshSession(String email) {
        return issueLoginResponse(getAuthenticatedAdmin(email));
    }

    @Transactional
    public void updatePassword(String email, UpdateAdminPasswordRequest request) {
        AdminUser user = repository.findByEmail(email)
                .orElseThrow(() -> new UnauthorizedException("Authenticated admin account not found."));
        user.changePasswordHash(passwordHasher.hash(request.newPassword()));
    }

    private LoginResponse issueLoginResponse(AdminProfileDto profile) {
        JwtIssuerService.IssuedToken issued = jwtIssuerService.issueAdminToken(
                profile.id(),
                profile.email(),
                profile.name(),
                profile.role()
        );
        return new LoginResponse(
                issued.accessToken(),
                BEARER_TYPE,
                issued.expiresAt(),
                issued.expiresInSeconds(),
                profile
        );
    }

    private Set<String> parseAllowedEmails(String raw) {
        if (raw == null || raw.isBlank()) {
            return Set.of();
        }
        return Arrays.stream(raw.split(","))
                .map(TextSanitizer::normalizeEmail)
                .filter(Objects::nonNull)
                .collect(Collectors.toUnmodifiableSet());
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
