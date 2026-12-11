package dev.portfolio.api;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

@QuarkusTest
class AdminSettingsResourceTest {

    @Test
    void shouldRequireAuthenticationForAdminSettings() {
        given()
                .when()
                .get("/admin/settings")
                .then()
                .statusCode(401);
    }

    @Test
    void shouldReadAndUpdateRuntimeSettingsAndEnforceModuleGuards() {
        String token = TestAuthHelper.loginAsAdmin();

        given()
                .when()
                .get("/public/site-config")
                .then()
                .statusCode(200)
                .body("projectsEnabled", equalTo(true))
                .body("aboutEnabled", equalTo(true))
                .body("experiencesEnabled", equalTo(true))
                .body("contactEnabled", equalTo(true))
                .body("adminLinkEnabled", equalTo(true));

        given()
                .header("Authorization", "Bearer " + token)
                .when()
                .get("/admin/settings")
                .then()
                .statusCode(200)
                .body("id", notNullValue())
                .body("emailEnabled", equalTo(true))
                .body("storageProvider", equalTo("local"));

        // Desabilita modulos publicos e verifica bloqueio real (404) nas rotas e sub-rotas
        try {
            given()
                    .header("Authorization", "Bearer " + token)
                    .contentType("application/json")
                    .body("""
                            {
                              "emailEnabled": false,
                              "emailFrom": "Rodrigo <contato@rodrigo.dev>",
                              "emailTo": "destino@rodrigo.dev",
                              "storageProvider": "firebase",
                              "firebaseBucket": "portfolio-prod.appspot.com",
                              "firebaseFolder": "media-v1",
                              "storagePublicBaseUrl": "/public/media",
                              "projectsEnabled": false,
                              "aboutEnabled": false,
                              "experiencesEnabled": false,
                              "contactEnabled": false,
                              "adminLinkEnabled": false
                            }
                            """)
                    .when()
                    .put("/admin/settings")
                    .then()
                    .statusCode(200)
                    .body("projectsEnabled", equalTo(false))
                    .body("contactEnabled", equalTo(false))
                    .body("adminLinkEnabled", equalTo(false));

            given().when().get("/public/site-config").then().statusCode(200)
                    .body("projectsEnabled", equalTo(false))
                    .body("aboutEnabled", equalTo(false))
                    .body("adminLinkEnabled", equalTo(false));

            given().when().get("/public/projects").then().statusCode(404);
            given().when().get("/public/projects/any-slug").then().statusCode(404);
            given().when().get("/public/experiences").then().statusCode(404);
            given().contentType("application/json")
                    .body("{\"senderName\":\"A\",\"senderEmail\":\"a@b.com\",\"subject\":\"S\",\"message\":\"M\"}")
                    .when().post("/public/contact").then().statusCode(404);
        } finally {
            // Restaura configuracoes padrao do perfil %test para nao afetar outros testes
            given()
                    .header("Authorization", "Bearer " + token)
                    .contentType("application/json")
                    .body("""
                            {
                              "emailEnabled": true,
                              "emailFrom": "Portfolio <onboarding@resend.dev>",
                              "emailTo": "owner@portfolio.test",
                              "storageProvider": "local",
                              "firebaseBucket": null,
                              "firebaseFolder": "portfolio",
                              "storagePublicBaseUrl": "/public/media",
                              "projectsEnabled": true,
                              "aboutEnabled": true,
                              "experiencesEnabled": true,
                              "contactEnabled": true,
                              "adminLinkEnabled": true
                            }
                            """)
                    .when()
                    .put("/admin/settings")
                    .then()
                    .statusCode(200);
        }
    }
}
