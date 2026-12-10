package dev.portfolio.api;

import static io.restassured.RestAssured.given;

final class TestAuthHelper {

    private TestAuthHelper() {
    }

    static String loginAsAdmin() {
        return given()
                .contentType("application/json")
                .body("""
                        {
                          "email": "admin@portfolio.test",
                          "password": "TestAdmin@123"
                        }
                        """)
                .when()
                .post("/auth/login")
                .then()
                .statusCode(200)
                .extract()
                .path("accessToken");
    }
}
