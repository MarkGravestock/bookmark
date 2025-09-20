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
            .get("/v3/api-docs")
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
            .get("/swagger-ui/index.html")
            .then()
            .statusCode(SC_OK)
            .contentType("text/html");
    }
}