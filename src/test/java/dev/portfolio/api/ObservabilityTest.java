package dev.portfolio.api;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

@QuarkusTest
class ObservabilityTest {

    @Test
    void healthEndpointShouldBeUp() {
        given()
                .when()
                .get("/q/health")
                .then()
                .statusCode(200)
                .body("status", equalTo("UP"));
    }

    @Test
    void openApiSchemaShouldBeAccessible() {
        given()
                .when()
                .get("/q/openapi")
                .then()
                .statusCode(200);
    }

    @Test
    void shouldGenerateCorrelationIdWhenMissing() {
        String returnedId = given()
                .contentType("application/json")
                .body("{\"email\":\"invalid\",\"password\":\"\"}")
                .when()
                .post("/auth/login")
                .then()
                .statusCode(400)
                .header("x-correlation-id", notNullValue())
                .body("correlationId", notNullValue())
                .extract()
                .header("x-correlation-id");

        assertDoesNotThrow(() -> UUID.fromString(returnedId));
    }

    @Test
    void shouldPropagateProvidedCorrelationId() {
        String customCorrelationId = UUID.randomUUID().toString();

        given()
                .header("x-correlation-id", customCorrelationId)
                .contentType("application/json")
                .body("{\"email\":\"wrong@portfolio.test\",\"password\":\"wrong\"}")
                .when()
                .post("/auth/login")
                .then()
                .statusCode(401)
                .header("x-correlation-id", equalTo(customCorrelationId))
                .body("correlationId", equalTo(customCorrelationId));
    }
}
