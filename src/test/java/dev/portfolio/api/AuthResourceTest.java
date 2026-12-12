package dev.portfolio.api;

import dev.portfolio.api.modules.auth.GooglePublicKeyProvider;
import io.quarkus.test.InjectMock;
import io.quarkus.test.junit.QuarkusTest;
import io.smallrye.jwt.build.Jwt;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.nullValue;
import static org.mockito.Mockito.when;

@QuarkusTest
class AuthResourceTest {

    private static final String TEST_ADMIN_EMAIL = "admin@portfolio.test";
    private static final String TEST_ADMIN_PASSWORD = "TestAdmin@123";
    private static final String FIREBASE_TEST_PROJECT = "test-portfolio-firebase";
    private static KeyPair googleKeyPair;

    @InjectMock
    GooglePublicKeyProvider googlePublicKeyProvider;

    @BeforeAll
    static void generateGoogleKeys() throws Exception {
        KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(2048);
        googleKeyPair = generator.generateKeyPair();
    }

    @Test
    void shouldLoginAndAccessProtectedAdminMeEndpoint() {
        String token = given()
                .contentType("application/json")
                .body("""
                        {
                          "email": "%s",
                          "password": "%s"
                        }
                        """.formatted(TEST_ADMIN_EMAIL, TEST_ADMIN_PASSWORD))
                .when()
                .post("/auth/login")
                .then()
                .statusCode(200)
                .body("accessToken", notNullValue())
                .body("tokenType", equalTo("Bearer"))
                .body("expiresAt", notNullValue())
                .body("expiresInSeconds", equalTo(3600))
                .body("user.email", equalTo(TEST_ADMIN_EMAIL))
                .body("user.role", equalTo("ADMIN"))
                .body("user.passwordHash", nullValue())
                .extract()
                .path("accessToken");

        given()
                .header("Authorization", "Bearer " + token)
                .when()
                .get("/admin/me")
                .then()
                .statusCode(200)
                .body("email", equalTo(TEST_ADMIN_EMAIL))
                .body("role", equalTo("ADMIN"))
                .body("passwordHash", nullValue());
    }

    @Test
    void shouldAuthenticateAllowlistedGoogleEmailsAndRejectOthers() throws Exception {
        when(googlePublicKeyProvider.loadPublicKeys()).thenReturn(Map.of("kid-google-1", googleKeyPair.getPublic()));
        long now = Instant.now().getEpochSecond();

        String allowedToken = FirebaseIdTokenVerifierTest.signToken(
                "kid-google-1",
                FIREBASE_TEST_PROJECT,
                "https://securetoken.google.com/" + FIREBASE_TEST_PROJECT,
                "google-uid-1",
                "rodrigotgranada@gmail.com",
                true,
                now - 10,
                now + 300,
                googleKeyPair.getPrivate()
        );

        String adminJwt = given()
                .contentType("application/json")
                .body("""
                        {"idToken": "%s"}
                        """.formatted(allowedToken))
                .when()
                .post("/auth/google")
                .then()
                .statusCode(200)
                .body("accessToken", notNullValue())
                .body("user.email", equalTo("rodrigotgranada@gmail.com"))
                .body("user.role", equalTo("ADMIN"))
                .extract()
                .path("accessToken");

        given()
                .header("Authorization", "Bearer " + adminJwt)
                .when()
                .get("/admin/me")
                .then()
                .statusCode(200)
                .body("email", equalTo("rodrigotgranada@gmail.com"));

        String unauthorizedGoogleToken = FirebaseIdTokenVerifierTest.signToken(
                "kid-google-1",
                FIREBASE_TEST_PROJECT,
                "https://securetoken.google.com/" + FIREBASE_TEST_PROJECT,
                "google-uid-2",
                "intruso@gmail.com",
                true,
                now - 10,
                now + 300,
                googleKeyPair.getPrivate()
        );

        given()
                .contentType("application/json")
                .body("""
                        {"idToken": "%s"}
                        """.formatted(unauthorizedGoogleToken))
                .when()
                .post("/auth/google")
                .then()
                .statusCode(403);
    }

    @Test
    void shouldRejectInvalidCredentialsWithStandardErrorPayload() {
        given()
                .contentType("application/json")
                .body("""
                        {
                          "email": "%s",
                          "password": "WrongPassword123"
                        }
                        """.formatted(TEST_ADMIN_EMAIL))
                .when()
                .post("/auth/login")
                .then()
                .statusCode(401)
                .body("status", equalTo(401))
                .body("title", equalTo("Unauthorized"))
                .body("detail", equalTo("Invalid email or password."))
                .body("correlationId", notNullValue())
                .body("timestamp", notNullValue());
    }

    @Test
    void shouldValidateLoginPayload() {
        given()
                .contentType("application/json")
                .body("""
                        {
                          "email": "not-an-email",
                          "password": ""
                        }
                        """)
                .when()
                .post("/auth/login")
                .then()
                .statusCode(400)
                .body("status", equalTo(400))
                .body("title", equalTo("Validation Error"))
                .body("detail", containsString("email"))
                .body("detail", containsString("password"));
    }

    @Test
    void shouldReturn401WhenAccessingAdminWithoutToken() {
        given()
                .when()
                .get("/admin/me")
                .then()
                .statusCode(401);
    }

    @Test
    void shouldReturn403WhenAccessingAdminWithoutAdminRole() {
        String nonAdminToken = Jwt.issuer("https://portfolio-api.dev")
                .subject(UUID.randomUUID().toString())
                .upn("guest@portfolio.test")
                .groups(Set.of("GUEST"))
                .expiresIn(Duration.ofMinutes(5))
                .sign();

        given()
                .header("Authorization", "Bearer " + nonAdminToken)
                .when()
                .get("/admin/me")
                .then()
                .statusCode(403);
    }

    @Test
    void shouldAllowGoogleAdminToDefineFallbackPasswordAndLoginWithPassword() throws Exception {
        when(googlePublicKeyProvider.loadPublicKeys()).thenReturn(Map.of("kid-google-1", googleKeyPair.getPublic()));
        long now = Instant.now().getEpochSecond();

        String googleToken = FirebaseIdTokenVerifierTest.signToken(
                "kid-google-1",
                FIREBASE_TEST_PROJECT,
                "https://securetoken.google.com/" + FIREBASE_TEST_PROJECT,
                "google-uid-reset",
                "rtgranada@gmail.com",
                true,
                now - 10,
                now + 300,
                googleKeyPair.getPrivate()
        );

        String adminJwt = given()
                .contentType("application/json")
                .body("{\"idToken\": \"%s\"}".formatted(googleToken))
                .when()
                .post("/auth/google")
                .then()
                .statusCode(200)
                .extract()
                .path("accessToken");

        given()
                .header("Authorization", "Bearer " + adminJwt)
                .contentType("application/json")
                .body("{\"newPassword\": \"123\"}")
                .when()
                .put("/admin/account/password")
                .then()
                .statusCode(400);

        given()
                .header("Authorization", "Bearer " + adminJwt)
                .contentType("application/json")
                .body("{\"newPassword\": \"NovaSenhaSegura@2026\"}")
                .when()
                .put("/admin/account/password")
                .then()
                .statusCode(204);

        given()
                .contentType("application/json")
                .body("""
                        {
                          "email": "rtgranada@gmail.com",
                          "password": "NovaSenhaSegura@2026"
                        }
                        """)
                .when()
                .post("/auth/login")
                .then()
                .statusCode(200)
                .body("accessToken", notNullValue())
                .body("user.email", equalTo("rtgranada@gmail.com"));
    }

    @Test
    void shouldRefreshAuthenticatedAdminSessionToken() {
        given()
                .when()
                .post("/admin/account/refresh")
                .then()
                .statusCode(401);

        String token = TestAuthHelper.loginAsAdmin();

        given()
                .header("Authorization", "Bearer " + token)
                .when()
                .post("/admin/account/refresh")
                .then()
                .statusCode(200)
                .body("accessToken", notNullValue())
                .body("user.role", equalTo("ADMIN"));
    }
}
