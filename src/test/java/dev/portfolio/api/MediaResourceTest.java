package dev.portfolio.api;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;

@QuarkusTest
class MediaResourceTest {

    @Test
    void shouldRequireAuthForMediaUpload() {
        given()
                .multiPart("file", "image.png", new byte[]{(byte) 0x89, 0x50, 0x4E, 0x47}, "image/png")
                .when()
                .post("/admin/media/upload")
                .then()
                .statusCode(401);
    }

    @Test
    void shouldUploadValidPngAndServeViaPublicMediaFallback() {
        String token = TestAuthHelper.loginAsAdmin();
        byte[] pngHeader = new byte[]{(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A, 0x00, 0x00};

        String url = given()
                .header("Authorization", "Bearer " + token)
                .multiPart("file", "architecture.png", pngHeader, "image/png")
                .when()
                .post("/admin/media/upload")
                .then()
                .statusCode(200)
                .body("contentType", equalTo("image/png"))
                .body("url", equalTo("/public/media/architecture.png"))
                .extract()
                .path("url");

        given()
                .when()
                .get(url)
                .then()
                .statusCode(200)
                .contentType("image/png")
                .header("Content-Disposition", equalTo("inline; filename=\"architecture.png\""));

        given()
                .queryParam("download", true)
                .when()
                .get(url)
                .then()
                .statusCode(200)
                .header("Content-Disposition", equalTo("attachment; filename=\"architecture.png\""));
    }

    @Test
    void shouldRejectSpoofedPngPayload() {
        String token = TestAuthHelper.loginAsAdmin();

        given()
                .header("Authorization", "Bearer " + token)
                .multiPart("file", "spoofed.png", "plain-text-not-png".getBytes(), "image/png")
                .when()
                .post("/admin/media/upload")
                .then()
                .statusCode(422)
                .body("title", equalTo("Business Rule Violation"));
    }
}
