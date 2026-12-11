package dev.portfolio.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import dev.portfolio.api.common.exception.UnauthorizedException;
import dev.portfolio.api.modules.auth.FirebaseIdTokenVerifier;
import dev.portfolio.api.modules.auth.GooglePublicKeyProvider;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.PrivateKey;
import java.security.Signature;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class FirebaseIdTokenVerifierTest {

    private static final String PROJECT_ID = "rodrigo-granada";
    private static final String KID = "kid-test-1";
    private static KeyPair keyPair;

    @BeforeAll
    static void initKeys() throws Exception {
        KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(2048);
        keyPair = generator.generateKeyPair();
    }

    @Test
    void shouldVerifyValidFirebaseIdToken() throws Exception {
        GooglePublicKeyProvider keyProvider = mock(GooglePublicKeyProvider.class);
        when(keyProvider.loadPublicKeys()).thenReturn(Map.of(KID, keyPair.getPublic()));

        FirebaseIdTokenVerifier verifier = new FirebaseIdTokenVerifier(keyProvider, new ObjectMapper(), PROJECT_ID);
        long now = Instant.now().getEpochSecond();
        String token = signToken(
                KID,
                PROJECT_ID,
                "https://securetoken.google.com/" + PROJECT_ID,
                "uid-123",
                "rtgranada@gmail.com",
                true,
                now - 10,
                now + 300,
                keyPair.getPrivate()
        );

        var identity = verifier.verify(token);
        assertEquals("rtgranada@gmail.com", identity.email());
        assertEquals("uid-123", identity.subject());
    }

    @Test
    void shouldRejectExpiredUnverifiedOrWrongAudienceTokens() throws Exception {
        GooglePublicKeyProvider keyProvider = mock(GooglePublicKeyProvider.class);
        when(keyProvider.loadPublicKeys()).thenReturn(Map.of(KID, keyPair.getPublic()));

        FirebaseIdTokenVerifier verifier = new FirebaseIdTokenVerifier(keyProvider, new ObjectMapper(), PROJECT_ID);
        long now = Instant.now().getEpochSecond();

        String expired = signToken(KID, PROJECT_ID, "https://securetoken.google.com/" + PROJECT_ID,
                "uid-1", "rtgranada@gmail.com", true, now - 100, now - 5, keyPair.getPrivate());
        assertThrows(UnauthorizedException.class, () -> verifier.verify(expired));

        String unverified = signToken(KID, PROJECT_ID, "https://securetoken.google.com/" + PROJECT_ID,
                "uid-1", "rtgranada@gmail.com", false, now - 10, now + 300, keyPair.getPrivate());
        assertThrows(UnauthorizedException.class, () -> verifier.verify(unverified));

        String wrongAud = signToken(KID, "other-project", "https://securetoken.google.com/other-project",
                "uid-1", "rtgranada@gmail.com", true, now - 10, now + 300, keyPair.getPrivate());
        assertThrows(UnauthorizedException.class, () -> verifier.verify(wrongAud));
    }

    static String signToken(
            String kid,
            String aud,
            String iss,
            String sub,
            String email,
            boolean emailVerified,
            long iat,
            long exp,
            PrivateKey privateKey
    ) throws Exception {
        Base64.Encoder encoder = Base64.getUrlEncoder().withoutPadding();
        String headerJson = """
                {"alg":"RS256","typ":"JWT","kid":"%s"}""".formatted(kid);
        String payloadJson = """
                {"aud":"%s","iss":"%s","sub":"%s","email":"%s","email_verified":%s,"name":"Rodrigo Granada","iat":%d,"exp":%d}"""
                .formatted(aud, iss, sub, email, emailVerified, iat, exp);

        String signingInput = encoder.encodeToString(headerJson.getBytes(StandardCharsets.UTF_8))
                + "."
                + encoder.encodeToString(payloadJson.getBytes(StandardCharsets.UTF_8));

        Signature signature = Signature.getInstance("SHA256withRSA");
        signature.initSign(privateKey);
        signature.update(signingInput.getBytes(StandardCharsets.US_ASCII));
        return signingInput + "." + encoder.encodeToString(signature.sign());
    }
}
