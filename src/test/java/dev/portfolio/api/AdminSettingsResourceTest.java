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
    void shouldReadAndUpdateRuntimeSettingsAndRestoreTestDefaults() {
        String token = TestAuthHelper.loginAsAdmin();

        given()
                .header("Authorization", "Bearer " + token)
                .when()
                .get("/admin/settings")
                .then()
                .statusCode(200)
                .body("id", notNullValue())
                .body("emailEnabled", equalTo(true))
                .body("storageProvider", equalTo("local"));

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
                          "storagePublicBaseUrl": "/public/media"
                        }
                        """)
                .when()
                .put("/admin/settings")
                .then()
                .statusCode(200)
                .body("emailEnabled", equalTo(false))
                .body("storageProvider", equalTo("firebase"))
                .body("firebaseBucket", equalTo("portfolio-prod.appspot.com"));

        given()
                .header("Authorization", "Bearer " + token)
                .when()
                .get("/admin/settings")
                .then()
                .statusCode(200)
                .body("emailEnabled", equalTo(false))
                .body("emailTo", equalTo("destino@rodrigo.dev"));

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
                          "storagePublicBaseUrl": "/public/media"
                        }
                        """)
                .when()
                .put("/admin/settings")
                .then()
                .statusCode(200);
    }
}
