package dev.portfolio.api.common.security;

import io.smallrye.jwt.build.Jwt;
import jakarta.enterprise.context.ApplicationScoped;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.time.Duration;
import java.time.Instant;
import java.util.Set;
import java.util.UUID;

/**
 * Emissor nativo de tokens JWT assinados via SmallRye JWT Build.
 */
@ApplicationScoped
public class JwtIssuerService {

    @ConfigProperty(name = "portfolio.jwt.issuer")
    String issuer;

    @ConfigProperty(name = "portfolio.jwt.expiration-seconds", defaultValue = "3600")
    long expirationSeconds;

    public IssuedToken issueAdminToken(UUID userId, String email, String name, String role) {
        Instant now = Instant.now();
        Instant expiresAt = now.plusSeconds(expirationSeconds);

        String token = Jwt.issuer(issuer)
                .subject(userId.toString())
                .upn(email)
                .groups(Set.of(role))
                .claim("name", name)
                .issuedAt(now)
                .expiresIn(Duration.ofSeconds(expirationSeconds))
                .sign();

        return new IssuedToken(token, expiresAt, expirationSeconds);
    }

    public record IssuedToken(String accessToken, Instant expiresAt, long expiresInSeconds) {
    }
}
