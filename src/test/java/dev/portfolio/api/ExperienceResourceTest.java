package dev.portfolio.api;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;

@QuarkusTest
class ExperienceResourceTest {

    @Test
    void shouldPerformFullExperienceCrudAndEnforceDateRules() {
        String token = TestAuthHelper.loginAsAdmin();

        String createdId = given()
                .header("Authorization", "Bearer " + token)
                .contentType("application/json")
                .body("""
                        {
                          "title": "Engenheiro de Software Full Stack",
                          "organization": "Esporte Clube Pelotas",
                          "type": "WORK",
                          "location": "Pelotas, RS",
                          "startDate": "2024-03-01T00:00:00Z",
                          "current": true,
                          "description": "Desenvolvimento do portal institucional e area do torcedor.",
                          "highlights": "Next.js + API REST + SEO",
                          "displayOrder": 1
                        }
                        """)
                .when()
                .post("/admin/experiences")
                .then()
                .statusCode(201)
                .body("current", equalTo(true))
                .extract()
                .path("id");

        given()
                .when()
                .get("/public/experiences")
                .then()
                .statusCode(200)
                .body("size()", greaterThanOrEqualTo(1))
                .body("id", hasItem(createdId));

        given()
                .header("Authorization", "Bearer " + token)
                .contentType("application/json")
                .body("""
                        {
                          "title": "Engenheiro de Software Senior",
                          "organization": "Esporte Clube Pelotas",
                          "type": "WORK",
                          "location": "Pelotas, RS",
                          "startDate": "2024-03-01T00:00:00Z",
                          "endDate": "2025-10-01T00:00:00Z",
                          "current": false,
                          "description": "Arquitetura e evolucao do portal.",
                          "displayOrder": 0
                        }
                        """)
                .when()
                .put("/admin/experiences/" + createdId)
                .then()
                .statusCode(200)
                .body("title", equalTo("Engenheiro de Software Senior"));

        given()
                .header("Authorization", "Bearer " + token)
                .when()
                .delete("/admin/experiences/" + createdId)
                .then()
                .statusCode(204);

        given()
                .when()
                .get("/public/experiences")
                .then()
                .statusCode(200)
                .body("id", not(hasItem(createdId)));
    }

    @Test
    void shouldRejectInvalidExperienceDates() {
        String token = TestAuthHelper.loginAsAdmin();

        given()
                .header("Authorization", "Bearer " + token)
                .contentType("application/json")
                .body("""
                        {
                          "title": "Invalida",
                          "organization": "Org",
                          "type": "EDUCATION",
                          "startDate": "2025-05-01T00:00:00Z",
                          "endDate": "2024-01-01T00:00:00Z",
                          "current": false,
                          "description": "Erro de periodo",
                          "displayOrder": 0
                        }
                        """)
                .when()
                .post("/admin/experiences")
                .then()
                .statusCode(422);
    }
}
