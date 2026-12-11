package dev.portfolio.api;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.notNullValue;

@QuarkusTest
class ProfileResourceTest {

    @Test
    void shouldRejectUnauthenticatedAdminProfileUpdate() {
        given()
                .contentType("application/json")
                .body("{}")
                .when()
                .put("/admin/profile")
                .then()
                .statusCode(401);
    }

    @Test
    void shouldUpsertProfileInvalidateCacheAndExposePublicly() {
        String token = TestAuthHelper.loginAsAdmin();

        given()
                .header("Authorization", "Bearer " + token)
                .contentType("application/json")
                .body("""
                        {
                          "fullName": "Rafael Tavares",
                          "headline": "Backend Java & Next.js Engineer",
                          "pitch": "Construindo sistemas escalaveis.",
                          "bio": "Engenheiro de software focado em Java 21 e Quarkus.",
                          "location": "Pelotas, RS",
                          "availabilityStatus": "OPEN_TO_WORK",
                          "contactEmail": "rafael@portfolio.dev",
                          "githubUrl": "https://github.com/rafael",
                          "linkedinUrl": "https://linkedin.com/in/rafael",
                          "whatsappUrl": "https://wa.me/5553999999999",
                          "instagramUrl": "https://instagram.com/rafael",
                          "twitterUrl": "https://x.com/rafael",
                          "avatarUrl": "/public/media/avatar.png",
                          "resumePdfUrl": "/public/media/cv.pdf",
                          "stacks": [
                            { "category": "Backend", "name": "Java 21", "displayOrder": 0 },
                            { "category": "Backend", "name": "Quarkus 3", "displayOrder": 1 }
                          ],
                          "socialLinks": [
                            { "network": "GITHUB", "handle": "rafael", "displayOrder": 0 },
                            { "network": "INSTAGRAM", "handle": "@rafael", "displayOrder": 1 },
                            { "network": "TWITTER", "handle": "rafael", "displayOrder": 2 }
                          ]
                        }
                        """)
                .when()
                .put("/admin/profile")
                .then()
                .statusCode(200)
                .body("id", notNullValue())
                .body("headline", equalTo("Backend Java & Next.js Engineer"))
                .body("socialLinks", hasSize(3))
                .body("stacks", hasSize(2));

        given()
                .when()
                .get("/public/profile")
                .then()
                .statusCode(200)
                .body("fullName", equalTo("Rafael Tavares"))
                .body("instagramUrl", equalTo("https://instagram.com/rafael"))
                .body("twitterUrl", equalTo("https://x.com/rafael"))
                .body("socialLinks[0].url", equalTo("https://github.com/rafael"))
                .body("socialLinks[1].handle", equalTo("rafael"))
                .body("stacks", hasSize(2));

        // Atualiza novamente para validar invalidação do cache publico
        given()
                .header("Authorization", "Bearer " + token)
                .contentType("application/json")
                .body("""
                        {
                          "fullName": "Rafael Tavares",
                          "headline": "Senior Java 21 & Quarkus Architect",
                          "pitch": "Construindo sistemas escalaveis.",
                          "bio": "Engenheiro de software focado em Java 21 e Quarkus.",
                          "location": "Pelotas, RS",
                          "availabilityStatus": "FREELANCE",
                          "contactEmail": "rafael@portfolio.dev",
                          "stacks": [
                            { "category": "Backend", "name": "Quarkus 3", "displayOrder": 0 }
                          ]
                        }
                        """)
                .when()
                .put("/admin/profile")
                .then()
                .statusCode(200);

        given()
                .when()
                .get("/public/profile")
                .then()
                .statusCode(200)
                .body("headline", equalTo("Senior Java 21 & Quarkus Architect"))
                .body("availabilityStatus", equalTo("FREELANCE"))
                .body("stacks", hasSize(1));
    }

    @Test
    void shouldRejectBlobUrlInProfileMedia() {
        String token = TestAuthHelper.loginAsAdmin();

        given()
                .header("Authorization", "Bearer " + token)
                .contentType("application/json")
                .body("""
                        {
                          "fullName": "Rafael",
                          "headline": "Engineer",
                          "pitch": "Pitch",
                          "bio": "Bio",
                          "availabilityStatus": "OPEN_TO_WORK",
                          "contactEmail": "rafael@portfolio.dev",
                          "avatarUrl": "blob:http://localhost:3000/1234",
                          "stacks": []
                        }
                        """)
                .when()
                .put("/admin/profile")
                .then()
                .statusCode(422)
                .body("title", equalTo("Business Rule Violation"));
    }

    @Test
    void shouldUpdateProfileSectionsIndependentlyViaPatchEndpoints() {
        String token = TestAuthHelper.loginAsAdmin();

        given()
                .header("Authorization", "Bearer " + token)
                .contentType("application/json")
                .body("""
                        {
                          "contactEmail": "apenas-email@portfolio.dev",
                          "socialLinks": [
                            { "network": "GITHUB", "handle": "granada-dev", "displayOrder": 0 }
                          ]
                        }
                        """)
                .when()
                .patch("/admin/profile/channels")
                .then()
                .statusCode(200)
                .body("contactEmail", equalTo("apenas-email@portfolio.dev"))
                .body("githubUrl", equalTo("https://github.com/granada-dev"))
                .body("socialLinks", hasSize(1));

        given()
                .header("Authorization", "Bearer " + token)
                .contentType("application/json")
                .body("""
                        {
                          "fullName": "Rodrigo Granada",
                          "headline": "Arquiteto Java & Next.js",
                          "pitch": "Pitch atualizado",
                          "bio": "Bio atualizada",
                          "location": "Pelotas, RS",
                          "availabilityStatus": "EMPLOYED_OPEN"
                        }
                        """)
                .when()
                .patch("/admin/profile/basic")
                .then()
                .statusCode(200)
                .body("fullName", equalTo("Rodrigo Granada"))
                .body("contactEmail", equalTo("apenas-email@portfolio.dev"))
                .body("socialLinks", hasSize(1));

        given()
                .header("Authorization", "Bearer " + token)
                .contentType("application/json")
                .body("""
                        {
                          "avatarUrl": "/public/media/new-avatar.png",
                          "resumePdfUrl": "/public/media/new-cv.pdf"
                        }
                        """)
                .when()
                .patch("/admin/profile/media")
                .then()
                .statusCode(200)
                .body("avatarUrl", equalTo("/public/media/new-avatar.png"))
                .body("resumePdfUrl", equalTo("/public/media/new-cv.pdf"));

        given()
                .header("Authorization", "Bearer " + token)
                .contentType("application/json")
                .body("""
                        {
                          "stacks": [
                            { "category": "Backend", "name": "Quarkus 3", "displayOrder": 0 }
                          ]
                        }
                        """)
                .when()
                .patch("/admin/profile/stacks")
                .then()
                .statusCode(200)
                .body("stacks", hasSize(1))
                .body("contactEmail", equalTo("apenas-email@portfolio.dev"));
    }
}
