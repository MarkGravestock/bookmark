package com.markgravestock.bookmark;

import dasniko.testcontainers.keycloak.KeycloakContainer;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.junit.jupiter.Container;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.notNullValue;
import static org.apache.http.HttpStatus.*;

public class OpenApiDocumentationTest extends IntegrationTest {

    private static final String API_DOCS_ENDPOINT = "/v3/api-docs";
    private static final String SWAGGER_UI_ENDPOINT = "/swagger-ui/index.html";

    private static final String KEYCLOAK_REALM = "bookmark";

    @Container
    static KeycloakContainer keycloakContainer = new KeycloakContainer()
            .withRealmImportFile("bookmark-realm.json");

    @DynamicPropertySource
    static void registerKeycloakProperties(DynamicPropertyRegistry registry) {
        var issuerUri = keycloakContainer.getAuthServerUrl() + "/realms/" + KEYCLOAK_REALM;
        registry.add("spring.security.oauth2.resourceserver.jwt.issuer-uri", () -> issuerUri);
        registry.add("spring.security.oauth2.resourceserver.jwt.jwk-set-uri",
            () -> issuerUri + "/protocol/openid-connect/certs");
    }

    @Test
    void shouldProvideOpenApiSpecification() {
        given()
            .when()
            .get(API_DOCS_ENDPOINT)
            .then()
            .statusCode(SC_OK)
            .contentType(ContentType.JSON)
            .body("openapi", notNullValue())
            .body("info.title", notNullValue())
            .body("paths", notNullValue());
    }

    @Test
    void shouldProvideSwaggerUiInterface() {
        given()
            .when()
            .get(SWAGGER_UI_ENDPOINT)
            .then()
            .statusCode(SC_OK)
            .contentType(ContentType.HTML);
    }

    @Test
    void shouldDocumentRequestSchemas() {
        given()
            .when()
            .get(API_DOCS_ENDPOINT)
            .then()
            .statusCode(SC_OK)
            .body("components.schemas.CreateBookmarkRequest", notNullValue())
            .body("components.schemas.CreateBookmarkRequest.properties.userId.description", notNullValue())
            .body("components.schemas.CreateBookmarkRequest.properties.title.description", notNullValue())
            .body("components.schemas.CreateBookmarkRequest.properties.url.description", notNullValue())
            .body("components.schemas.CreateBookmarkRequest.properties.description.description", notNullValue());
    }

    @Test
    void shouldDocumentResponseSchemas() {
        given()
            .when()
            .get(API_DOCS_ENDPOINT)
            .then()
            .statusCode(SC_OK)
            .body("components.schemas.BookmarkResponse", notNullValue())
            .body("components.schemas.BookmarkResponse.properties.id.description", notNullValue())
            .body("components.schemas.BookmarkResponse.properties.userId.description", notNullValue())
            .body("components.schemas.BookmarkResponse.properties.title.description", notNullValue())
            .body("components.schemas.BookmarkResponse.properties.url.description", notNullValue())
            .body("components.schemas.BookmarkResponse.properties.createdAt.description", notNullValue());
    }

    @Test
    void shouldProvideApiMetadata() {
        given()
            .when()
            .get(API_DOCS_ENDPOINT)
            .then()
            .statusCode(SC_OK)
            .body("info.title", notNullValue())
            .body("info.version", notNullValue())
            .body("info.description", notNullValue());
    }
}