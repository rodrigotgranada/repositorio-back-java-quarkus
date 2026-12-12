package dev.portfolio.api;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.nullValue;

@QuarkusTest
class ProjectResourceTest {

    @Test
    void shouldManageProjectsFilterByTagAndRespectPublishAndPrivacyRules() {
        String token = TestAuthHelper.loginAsAdmin();

        String pelotasId = given()
                .header("Authorization", "Bearer " + token)
                .contentType("application/json")
                .body("""
                        {
                          "title": "Portal do Esporte Clube Pelotas",
                          "summary": "Portal oficial com alta performance e gestao editorial.",
                          "problemStatement": "Substituir site legado lento por arquitetura moderna.",
                          "architectureDecisions": "SSR/ISR no Next.js com API REST desacoplada.",
                          "tradeOffs": "Cache incremental com revalidacao sob demanda.",
                          "status": "IN_PRODUCTION",
                          "featured": true,
                          "published": true,
                          "coverImageUrl": "/public/media/ecp-cover.png",
                          "liveUrl": "https://ecpelotas.com.br",
                          "repositoryUrl": "https://github.com/org/private-repo",
                          "repositoryPrivate": true,
                          "repositoryNote": "Repositorio institucional privado",
                          "displayOrder": 0,
                          "tags": ["Next.js", "TypeScript", "Quarkus"],
                          "gallery": [
                            { "imageUrl": "/public/media/ecp-1.png", "caption": "Home", "displayOrder": 0 },
                            { "imageUrl": "/public/media/ecp-2.png", "caption": "Noticias", "displayOrder": 1 }
                          ]
                        }
                        """)
                .when()
                .post("/admin/projects")
                .then()
                .statusCode(201)
                .body("slug", equalTo("portal-do-esporte-clube-pelotas"))
                .body("repositoryPrivate", equalTo(true))
                .body("repositoryUrl", nullValue())
                .body("gallery", hasSize(2))
                .extract()
                .path("id");

        // Projeto rascunho nao publicado nao deve vazar na vitrine publica
        given()
                .header("Authorization", "Bearer " + token)
                .contentType("application/json")
                .body("""
                        {
                          "title": "Rascunho Interno",
                          "summary": "Nao publicado",
                          "problemStatement": "Problema",
                          "architectureDecisions": "Decisao",
                          "tradeOffs": "Trade-off",
                          "status": "IN_DEVELOPMENT",
                          "featured": false,
                          "published": false,
                          "displayOrder": 1,
                          "tags": ["Java"],
                          "gallery": []
                        }
                        """)
                .when()
                .post("/admin/projects")
                .then()
                .statusCode(201);

        given()
                .when()
                .get("/public/projects?tag=quarkus")
                .then()
                .statusCode(200)
                .body("slug", hasItem("portal-do-esporte-clube-pelotas"))
                .body("slug", not(hasItem("rascunho-interno")));

        given()
                .when()
                .get("/public/projects/portal-do-esporte-clube-pelotas")
                .then()
                .statusCode(200)
                .body("title", equalTo("Portal do Esporte Clube Pelotas"))
                .body("gallery", hasSize(2))
                .body("tags", hasSize(3));

        given()
                .when()
                .get("/public/projects/rascunho-interno")
                .then()
                .statusCode(404);

        // Slug duplicado deve falhar com 422
        given()
                .header("Authorization", "Bearer " + token)
                .contentType("application/json")
                .body("""
                        {
                          "title": "Outro Titulo",
                          "slug": "portal-do-esporte-clube-pelotas",
                          "summary": "Resumo",
                          "problemStatement": "Problema",
                          "architectureDecisions": "Decisao",
                          "tradeOffs": "Trade-off",
                          "status": "IN_DEVELOPMENT",
                          "featured": false,
                          "published": true,
                          "displayOrder": 2,
                          "tags": [],
                          "gallery": []
                        }
                        """)
                .when()
                .post("/admin/projects")
                .then()
                .statusCode(422);

        given()
                .header("Authorization", "Bearer " + token)
                .when()
                .delete("/admin/projects/" + pelotasId)
                .then()
                .statusCode(204);

        given()
                .when()
                .get("/public/projects/portal-do-esporte-clube-pelotas")
                .then()
                .statusCode(404);
    }

    @Test
    void shouldShiftConflictingOrdersAndSupportDragReorder() {
        String token = TestAuthHelper.loginAsAdmin();

        String firstId = given()
                .header("Authorization", "Bearer " + token)
                .contentType("application/json")
                .body("""
                        {
                          "title": "Projeto Ordem Zero A",
                          "summary": "Resumo A",
                          "problemStatement": "Problema A",
                          "architectureDecisions": "Arquitetura A",
                          "tradeOffs": "Trade-offs A",
                          "status": "IN_PRODUCTION",
                          "featured": true,
                          "published": true,
                          "displayOrder": 0,
                          "tags": [],
                          "gallery": []
                        }
                        """)
                .when()
                .post("/admin/projects")
                .then()
                .statusCode(201)
                .body("displayOrder", equalTo(0))
                .extract()
                .path("id");

        String secondId = given()
                .header("Authorization", "Bearer " + token)
                .contentType("application/json")
                .body("""
                        {
                          "title": "Projeto Ordem Zero B",
                          "summary": "Resumo B",
                          "problemStatement": "Problema B",
                          "architectureDecisions": "Arquitetura B",
                          "tradeOffs": "Trade-offs B",
                          "status": "IN_PRODUCTION",
                          "featured": true,
                          "published": true,
                          "displayOrder": 0,
                          "tags": [],
                          "gallery": []
                        }
                        """)
                .when()
                .post("/admin/projects")
                .then()
                .statusCode(201)
                .body("displayOrder", equalTo(0))
                .extract()
                .path("id");

        given()
                .header("Authorization", "Bearer " + token)
                .when()
                .get("/admin/projects/" + firstId)
                .then()
                .statusCode(200)
                .body("displayOrder", equalTo(1));

        given()
                .header("Authorization", "Bearer " + token)
                .contentType("application/json")
                .body("""
                        {
                          "orderedIds": ["%s", "%s"]
                        }
                        """.formatted(firstId, secondId))
                .when()
                .put("/admin/projects/reorder")
                .then()
                .statusCode(200)
                .body("[0].id", equalTo(firstId))
                .body("[0].displayOrder", equalTo(0))
                .body("[1].id", equalTo(secondId))
                .body("[1].displayOrder", equalTo(1));
    }
}
