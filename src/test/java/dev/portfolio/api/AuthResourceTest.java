package dev.portfolio.api;

import io.quarkus.test.junit.QuarkusTest;
import io.smallrye.jwt.build.Jwt;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.Set;
import java.util.UUID;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.nullValue;

@QuarkusTest
class AuthResourceTest {

    private static final String TEST_ADMIN_EMAIL = "admin@portfolio.test";
    private static final String TEST_ADMIN_PASSWORD = "TestAdmin@123";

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
}
