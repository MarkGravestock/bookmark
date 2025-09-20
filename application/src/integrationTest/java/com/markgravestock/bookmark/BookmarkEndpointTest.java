package com.markgravestock.bookmark;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.MSSQLServerContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
@Disabled
public class BookmarkEndpointTest {

    @Container
    static MSSQLServerContainer<?> mssqlContainer = new MSSQLServerContainer<>("mcr.microsoft.com/mssql/server:2022-latest")
            .acceptLicense();

    @LocalServerPort
    private int port;

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", mssqlContainer::getJdbcUrl);
        registry.add("spring.datasource.username", mssqlContainer::getUsername);
        registry.add("spring.datasource.password", mssqlContainer::getPassword);
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "create-drop");
        registry.add("spring.jpa.database-platform", () -> "org.hibernate.dialect.SQLServerDialect");
    }

    @BeforeEach
    void setUp() {
        RestAssured.port = port;
    }

    @Test
    void shouldCreateBookmarkForUser() {
        String bookmarkRequest = """
                {
                    "userId": "user123",
                    "title": "Spring Boot Documentation",
                    "url": "https://docs.spring.io/spring-boot/docs/current/reference/html/",
                    "description": "Official Spring Boot reference documentation"
                }
                """;

        given()
                .contentType(ContentType.JSON)
                .body(bookmarkRequest)
                .when()
                .post("/bookmarks")
                .then()
                .statusCode(201)
                .contentType(ContentType.JSON)
                .body("id", notNullValue())
                .body("userId", equalTo("user123"))
                .body("title", equalTo("Spring Boot Documentation"))
                .body("url", equalTo("https://docs.spring.io/spring-boot/docs/current/reference/html/"))
                .body("description", equalTo("Official Spring Boot reference documentation"))
                .body("createdAt", notNullValue());
    }

    @Test
    void shouldReturnBadRequestWhenMissingRequiredFields() {
        String invalidBookmarkRequest = """
                {
                    "userId": "user123"
                }
                """;

        given()
                .contentType(ContentType.JSON)
                .body(invalidBookmarkRequest)
                .when()
                .post("/bookmarks")
                .then()
                .statusCode(400);
    }

    @Test
    void shouldReturnBadRequestWhenInvalidUrl() {
        String bookmarkRequest = """
                {
                    "userId": "user123",
                    "title": "Invalid URL Test",
                    "url": "not-a-valid-url",
                    "description": "Test with invalid URL"
                }
                """;

        given()
                .contentType(ContentType.JSON)
                .body(bookmarkRequest)
                .when()
                .post("/bookmarks")
                .then()
                .statusCode(400);
    }
}