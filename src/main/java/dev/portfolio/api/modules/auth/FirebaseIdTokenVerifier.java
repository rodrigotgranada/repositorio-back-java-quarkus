package dev.portfolio.api.modules.auth;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.portfolio.api.common.exception.UnauthorizedException;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.nio.charset.StandardCharsets;
import java.security.PublicKey;
import java.security.Signature;
import java.time.Clock;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;

/**
 * Verifica assinatura RSA e claims obrigatorios de um Firebase ID Token.
 */
@ApplicationScoped
public class FirebaseIdTokenVerifier {

    private static final String EXPECTED_ALG = "RS256";
    private static final String ISSUER_PREFIX = "https://securetoken.google.com/";
    private static final long CLOCK_SKEW_SECONDS = 60L;

    private final GooglePublicKeyProvider keyProvider;
    private final ObjectMapper objectMapper;
    private final String projectId;
    private final Clock clock;

    @Inject
    public FirebaseIdTokenVerifier(
            GooglePublicKeyProvider keyProvider,
            ObjectMapper objectMapper,
            @ConfigProperty(name = "portfolio.auth.google.project-id", defaultValue = "") String projectId
    ) {
        this(keyProvider, objectMapper, projectId, Clock.systemUTC());
    }

    FirebaseIdTokenVerifier(
            GooglePublicKeyProvider keyProvider,
            ObjectMapper objectMapper,
            String projectId,
            Clock clock
    ) {
        this.keyProvider = keyProvider;
        this.objectMapper = objectMapper;
        this.projectId = projectId == null ? "" : projectId.trim();
        this.clock = clock;
    }

    public VerifiedGoogleIdentity verify(String idToken) {
        if (projectId.isBlank()) {
            throw new UnauthorizedException("Firebase project ID is not configured.");
        }
        String[] parts = splitJwt(idToken);
        JsonNode header = decodeJsonPart(parts[0]);
        JsonNode payload = decodeJsonPart(parts[1]);

        validateHeaderAndSignature(parts[0], parts[1], parts[2], header);
        return validateClaims(payload);
    }

    private String[] splitJwt(String idToken) {
        if (idToken == null || idToken.isBlank()) {
            throw new UnauthorizedException("Invalid Google ID token.");
        }
        String[] parts = idToken.trim().split("\\.");
        if (parts.length != 3) {
            throw new UnauthorizedException("Malformed Google ID token.");
        }
        return parts;
    }

    private void validateHeaderAndSignature(String encodedHeader, String encodedPayload, String encodedSig, JsonNode header) {
        String alg = header.path("alg").asText("");
        String kid = header.path("kid").asText("");
        if (!EXPECTED_ALG.equals(alg) || kid.isBlank()) {
            throw new UnauthorizedException("Unsupported Google token algorithm.");
        }

        Map<String, PublicKey> keys = keyProvider.loadPublicKeys();
        PublicKey publicKey = keys.get(kid);
        if (publicKey == null) {
            throw new UnauthorizedException("Unknown Google signing key.");
        }

        boolean verified = verifyRsaSignature(encodedHeader + "." + encodedPayload, encodedSig, publicKey);
        if (!verified) {
            throw new UnauthorizedException("Invalid Google token signature.");
        }
    }

    private VerifiedGoogleIdentity validateClaims(JsonNode payload) {
        Instant now = clock.instant();
        long exp = payload.path("exp").asLong(0L);
        long iat = payload.path("iat").asLong(0L);
        if (exp <= now.getEpochSecond() || iat > now.getEpochSecond() + CLOCK_SKEW_SECONDS) {
            throw new UnauthorizedException("Google token expired or not yet valid.");
        }

        String aud = payload.path("aud").asText("");
        String iss = payload.path("iss").asText("");
        if (!projectId.equals(aud) || !(ISSUER_PREFIX + projectId).equals(iss)) {
            throw new UnauthorizedException("Invalid Google token audience or issuer.");
        }

        String subject = payload.path("sub").asText("");
        String email = payload.path("email").asText("");
        boolean emailVerified = payload.path("email_verified").asBoolean(false);
        if (subject.isBlank() || email.isBlank() || !emailVerified) {
            throw new UnauthorizedException("Google account e-mail must be verified.");
        }

        String name = payload.path("name").asText("");
        return new VerifiedGoogleIdentity(email, name.isBlank() ? email : name, subject);
    }

    private JsonNode decodeJsonPart(String encoded) {
        try {
            byte[] decoded = Base64.getUrlDecoder().decode(encoded);
            return objectMapper.readTree(decoded);
        } catch (Exception ex) {
            throw new UnauthorizedException("Invalid Google token encoding.");
        }
    }

    private boolean verifyRsaSignature(String signedContent, String encodedSignature, PublicKey publicKey) {
        try {
            Signature signature = Signature.getInstance("SHA256withRSA");
            signature.initVerify(publicKey);
            signature.update(signedContent.getBytes(StandardCharsets.US_ASCII));
            return signature.verify(Base64.getUrlDecoder().decode(encodedSignature));
        } catch (Exception ex) {
            return false;
        }
    }

    public record VerifiedGoogleIdentity(String email, String name, String subject) {
    }
}
