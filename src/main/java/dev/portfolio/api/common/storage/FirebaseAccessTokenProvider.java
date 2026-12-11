package dev.portfolio.api.common.storage;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.portfolio.api.common.exception.BusinessRuleException;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.eclipse.microprofile.rest.client.inject.RestClient;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.GeneralSecurityException;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.Signature;
import java.security.spec.PKCS8EncodedKeySpec;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Gera e armazena em cache tokens OAuth2 do Firebase a partir da Service Account (Base64 ou arquivo).
 */
@ApplicationScoped
public class FirebaseAccessTokenProvider {

    private static final String GRANT_TYPE = "urn:ietf:params:oauth:grant-type:jwt-bearer";
    private static final String STORAGE_SCOPE = "https://www.googleapis.com/auth/devstorage.read_write";
    private static final String DEFAULT_TOKEN_URI = "https://oauth2.googleapis.com/token";
    private static final long EXPIRY_SAFETY_SECONDS = 300;

    private final AtomicReference<CachedToken> cachedToken = new AtomicReference<>();

    @Inject
    ObjectMapper objectMapper;

    @Inject
    @RestClient
    GoogleOAuthRestClient oauthClient;

    @ConfigProperty(name = "portfolio.storage.firebase.service-account-base64")
    Optional<String> serviceAccountBase64;

    @ConfigProperty(name = "portfolio.storage.firebase.service-account-location")
    Optional<String> serviceAccountLocation;

    @ConfigProperty(name = "portfolio.storage.firebase.access-token")
    Optional<String> staticAccessToken;

    public String getAccessToken() {
        CachedToken current = cachedToken.get();
        Instant now = Instant.now();
        if (current != null && now.isBefore(current.expiresAt())) {
            return current.token();
        }

        Optional<ServiceAccountCredentials> credentials = loadServiceAccount();
        if (credentials.isEmpty()) {
            return staticAccessToken.map(String::trim)
                    .filter(s -> !s.isBlank())
                    .orElseThrow(() -> new BusinessRuleException(
                            "Firebase credentials are not configured (set FIREBASE_SERVICE_ACCOUNT_BASE64)."
                    ));
        }

        return refreshAndCacheToken(credentials.get(), now);
    }

    private String refreshAndCacheToken(ServiceAccountCredentials creds, Instant now) {
        String assertion = buildSignedJwtAssertion(creds, now);
        GoogleOAuthRestClient.OAuthTokenResponse response = oauthClient.exchangeJwt(GRANT_TYPE, assertion);
        if (response == null || response.access_token() == null || response.access_token().isBlank()) {
            throw new BusinessRuleException("Failed to obtain OAuth2 access token from Google.");
        }

        long ttl = Math.max(response.expires_in() - EXPIRY_SAFETY_SECONDS, 60);
        cachedToken.set(new CachedToken(response.access_token(), now.plusSeconds(ttl)));
        return response.access_token();
    }

    private Optional<ServiceAccountCredentials> loadServiceAccount() {
        String base64 = serviceAccountBase64.map(String::trim).orElse("");
        if (!base64.isBlank()) {
            byte[] decoded = Base64.getDecoder().decode(base64);
            return Optional.of(parseCredentials(decoded));
        }

        String location = serviceAccountLocation.map(String::trim).orElse("");
        if (location.isBlank()) {
            return Optional.empty();
        }

        try {
            byte[] bytes = Files.readAllBytes(Path.of(location));
            return Optional.of(parseCredentials(bytes));
        } catch (IOException ex) {
            throw new BusinessRuleException("Unable to read Firebase service account file.");
        }
    }

    private ServiceAccountCredentials parseCredentials(byte[] jsonBytes) {
        try {
            ServiceAccountCredentials creds = objectMapper.readValue(jsonBytes, ServiceAccountCredentials.class);
            if (creds.client_email() == null || creds.private_key() == null) {
                throw new BusinessRuleException("Invalid Firebase service account JSON.");
            }
            return creds;
        } catch (IOException ex) {
            throw new BusinessRuleException("Failed to parse Firebase service account JSON.");
        }
    }

    private String buildSignedJwtAssertion(ServiceAccountCredentials creds, Instant now) {
        try {
            String tokenUri = creds.token_uri() != null && !creds.token_uri().isBlank()
                    ? creds.token_uri()
                    : DEFAULT_TOKEN_URI;

            String headerJson = objectMapper.writeValueAsString(Map.of("alg", "RS256", "typ", "JWT"));
            String claimsJson = objectMapper.writeValueAsString(Map.of(
                    "iss", creds.client_email(),
                    "scope", STORAGE_SCOPE,
                    "aud", tokenUri,
                    "iat", now.getEpochSecond(),
                    "exp", now.plusSeconds(3600).getEpochSecond()
            ));

            String unsigned = base64Url(headerJson.getBytes(StandardCharsets.UTF_8))
                    + "."
                    + base64Url(claimsJson.getBytes(StandardCharsets.UTF_8));

            Signature signature = Signature.getInstance("SHA256withRSA");
            signature.initSign(parsePrivateKey(creds.private_key()));
            signature.update(unsigned.getBytes(StandardCharsets.UTF_8));

            return unsigned + "." + base64Url(signature.sign());
        } catch (IOException | GeneralSecurityException ex) {
            throw new BusinessRuleException("Failed to sign Firebase OAuth2 JWT assertion.");
        }
    }

    private PrivateKey parsePrivateKey(String pem) throws GeneralSecurityException {
        String cleaned = pem
                .replace("-----BEGIN PRIVATE KEY-----", "")
                .replace("-----END PRIVATE KEY-----", "")
                .replaceAll("\\s+", "");
        byte[] pkcs8Bytes = Base64.getDecoder().decode(cleaned);
        return KeyFactory.getInstance("RSA").generatePrivate(new PKCS8EncodedKeySpec(pkcs8Bytes));
    }

    private String base64Url(byte[] bytes) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private record CachedToken(String token, Instant expiresAt) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record ServiceAccountCredentials(String client_email, String private_key, String token_uri) {
    }
}
