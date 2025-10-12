package com.markgravestock.bookmark;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.containers.MSSQLServerContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.notNullValue;
import static org.apache.http.HttpStatus.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
public class OpenApiDocumentationTest {

    private static final String API_DOCS_ENDPOINT = "/v3/api-docs";
    private static final String SWAGGER_UI_ENDPOINT = "/swagger-ui/index.html";

    @Container
    @ServiceConnection
    static MSSQLServerContainer<?> mssqlContainer = new MSSQLServerContainer<>("mcr.microsoft.com/mssql/server:2022-latest")
            .acceptLicense();

    @LocalServerPort
    private int port;

    @BeforeEach
    void setUp() {
        RestAssured.port = port;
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