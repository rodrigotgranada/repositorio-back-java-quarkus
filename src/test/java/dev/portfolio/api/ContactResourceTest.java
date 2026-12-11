package dev.portfolio.api;

import dev.portfolio.api.common.email.ResendRestClient;
import io.quarkus.test.InjectMock;
import io.quarkus.test.junit.QuarkusTest;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.nullValue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@QuarkusTest
class ContactResourceTest {

    @InjectMock
    @RestClient
    ResendRestClient resendClient;

    @BeforeEach
    void setupMock() {
        when(resendClient.sendEmail(anyString(), any()))
                .thenReturn(new ResendRestClient.ResendEmailResponse("email_123"));
    }

    @Test
    void shouldPersistContactSendEmailAndManageAdminInbox() {
        String contactId = given()
                .contentType("application/json")
                .body("""
                        {
                          "senderName": "Joao Recrutador",
                          "senderEmail": "joao@empresa.com",
                          "subject": "Vaga Java Senior",
                          "message": "Gostaria de conversar sobre uma oportunidade.",
                          "website": ""
                        }
                        """)
                .when()
                .post("/public/contact")
                .then()
                .statusCode(201)
                .body("id", notNullValue())
                .body("status", equalTo("RECEIVED"))
                .extract()
                .path("id");

        verify(resendClient).sendEmail(anyString(), any());

        String token = TestAuthHelper.loginAsAdmin();

        given()
                .header("Authorization", "Bearer " + token)
                .when()
                .get("/admin/contacts?page=0&size=20")
                .then()
                .statusCode(200)
                .body("items.id", hasItem(contactId))
                .body("items.find { it.id == '" + contactId + "' }.emailNotificationStatus", equalTo("SENT"));

        given()
                .header("Authorization", "Bearer " + token)
                .when()
                .patch("/admin/contacts/" + contactId + "/read")
                .then()
                .statusCode(200)
                .body("read", equalTo(true))
                .body("readAt", notNullValue());

        given()
                .header("Authorization", "Bearer " + token)
                .when()
                .delete("/admin/contacts/" + contactId)
                .then()
                .statusCode(204);
    }

    @Test
    void shouldFallbackGracefullyWhenResendFails() {
        when(resendClient.sendEmail(anyString(), any()))
                .thenThrow(new RuntimeException("Resend API unavailable"));

        String contactId = given()
                .contentType("application/json")
                .body("""
                        {
                          "senderName": "Ana Tech Lead",
                          "senderEmail": "ana@tech.io",
                          "subject": "Consultoria Quarkus",
                          "message": "Precisamos de apoio em arquitetura.",
                          "website": ""
                        }
                        """)
                .when()
                .post("/public/contact")
                .then()
                .statusCode(201)
                .body("status", equalTo("RECEIVED"))
                .extract()
                .path("id");

        String token = TestAuthHelper.loginAsAdmin();

        given()
                .header("Authorization", "Bearer " + token)
                .when()
                .get("/admin/contacts")
                .then()
                .statusCode(200)
                .body("items.find { it.id == '" + contactId + "' }.emailNotificationStatus", equalTo("FAILED"));
    }

    @Test
    void shouldFilterSpamWhenHoneypotFieldIsFilled() {
        given()
                .contentType("application/json")
                .body("""
                        {
                          "senderName": "Spam Bot",
                          "senderEmail": "bot@spam.xyz",
                          "subject": "Buy crypto",
                          "message": "Spam link here",
                          "website": "https://spam.xyz"
                        }
                        """)
                .when()
                .post("/public/contact")
                .then()
                .statusCode(202)
                .body("id", nullValue())
                .body("status", equalTo("FILTERED"));

        verify(resendClient, never()).sendEmail(anyString(), any());

        String token = TestAuthHelper.loginAsAdmin();
        given()
                .header("Authorization", "Bearer " + token)
                .when()
                .get("/admin/contacts")
                .then()
                .statusCode(200)
                .body("items.senderEmail", not(hasItem("bot@spam.xyz")));
    }

    @Test
    void shouldSendAdminTestEmailUsingCurrentSettings() {
        given()
                .contentType("application/json")
                .when()
                .post("/admin/settings/test-email")
                .then()
                .statusCode(401);

        String token = TestAuthHelper.loginAsAdmin();
        given()
                .header("Authorization", "Bearer " + token)
                .contentType("application/json")
                .when()
                .post("/admin/settings/test-email")
                .then()
                .statusCode(200)
                .body("status", equalTo("SENT"));
    }

    @Test
    void shouldFallbackToProfileContactEmailWhenSettingsEmailToIsBlank() {
        String token = TestAuthHelper.loginAsAdmin();

        try {
            given()
                    .header("Authorization", "Bearer " + token)
                    .contentType("application/json")
                    .body("""
                            {
                              "contactEmail": "fallback-perfil@portfolio.dev",
                              "socialLinks": []
                            }
                            """)
                    .when()
                    .patch("/admin/profile/channels")
                    .then()
                    .statusCode(200);

            given()
                    .header("Authorization", "Bearer " + token)
                    .contentType("application/json")
                    .body("""
                            {
                              "emailEnabled": true,
                              "emailFrom": "Portfolio <onboarding@resend.dev>",
                              "emailTo": "",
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

            given()
                    .header("Authorization", "Bearer " + token)
                    .contentType("application/json")
                    .when()
                    .post("/admin/settings/test-email")
                    .then()
                    .statusCode(200)
                    .body("status", equalTo("SENT"));
        } finally {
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
