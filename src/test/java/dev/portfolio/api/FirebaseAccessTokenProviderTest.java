package dev.portfolio.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import dev.portfolio.api.common.exception.BusinessRuleException;
import dev.portfolio.api.common.storage.FirebaseAccessTokenProvider;
import dev.portfolio.api.common.storage.GoogleOAuthRestClient;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.util.Base64;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class FirebaseAccessTokenProviderTest {

    @Test
    void shouldSignJwtExchangeTokenAndCacheUntilNearExpiry() throws Exception {
        KeyPairGenerator gen = KeyPairGenerator.getInstance("RSA");
        gen.initialize(2048);
        KeyPair kp = gen.generateKeyPair();
        String pem = "-----BEGIN PRIVATE KEY-----\n"
                + Base64.getEncoder().encodeToString(kp.getPrivate().getEncoded())
                + "\n-----END PRIVATE KEY-----";

        ObjectMapper mapper = new ObjectMapper();
        String json = mapper.writeValueAsString(Map.of(
                "client_email", "firebase-adminsdk@test.iam.gserviceaccount.com",
                "private_key", pem,
                "token_uri", "https://oauth2.googleapis.com/token"
        ));
        String base64Json = Base64.getEncoder().encodeToString(json.getBytes(StandardCharsets.UTF_8));

        GoogleOAuthRestClient mockOAuth = mock(GoogleOAuthRestClient.class);
        when(mockOAuth.exchangeJwt(anyString(), anyString()))
                .thenReturn(new GoogleOAuthRestClient.OAuthTokenResponse("ya29.test-token", 3600, "Bearer"));

        FirebaseAccessTokenProvider provider = new FirebaseAccessTokenProvider();
        setField(provider, "objectMapper", mapper);
        setField(provider, "oauthClient", mockOAuth);
        setField(provider, "serviceAccountBase64", Optional.of(base64Json));
        setField(provider, "serviceAccountLocation", Optional.empty());
        setField(provider, "staticAccessToken", Optional.empty());

        String token1 = provider.getAccessToken();
        String token2 = provider.getAccessToken();

        assertEquals("ya29.test-token", token1);
        assertEquals("ya29.test-token", token2);
        verify(mockOAuth, times(1))
                .exchangeJwt(eq("urn:ietf:params:oauth:grant-type:jwt-bearer"), anyString());
    }

    @Test
    void shouldThrowWhenNoFirebaseCredentialsConfigured() throws Exception {
        FirebaseAccessTokenProvider provider = new FirebaseAccessTokenProvider();
        setField(provider, "objectMapper", new ObjectMapper());
        setField(provider, "oauthClient", mock(GoogleOAuthRestClient.class));
        setField(provider, "serviceAccountBase64", Optional.empty());
        setField(provider, "serviceAccountLocation", Optional.empty());
        setField(provider, "staticAccessToken", Optional.empty());

        assertThrows(BusinessRuleException.class, provider::getAccessToken);
    }

    private void setField(Object target, String name, Object value) throws ReflectiveOperationException {
        var field = target.getClass().getDeclaredField(name);
        field.setAccessible(true);
        field.set(target, value);
    }
}
