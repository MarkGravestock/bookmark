package com.markgravestock.bookmark;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.ValidatableResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.containers.MSSQLServerContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
public class BookmarkEndpointTest {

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

    @Nested
    class CreatingBookmarks {

        @Test
        void shouldCreateValidBookmark() {
            String validBookmarkRequest = validBookmarkJson(
                "user123",
                "Spring Boot Documentation",
                "https://docs.spring.io/spring-boot/docs/current/reference/html/",
                "Official Spring Boot reference documentation"
            );

            postBookmark(validBookmarkRequest)
                .statusCode(201)
                .contentType(ContentType.JSON)
                .body("id", notNullValue())
                .body("userId", equalTo("user123"))
                .body("title", equalTo("Spring Boot Documentation"))
                .body("url", equalTo("https://docs.spring.io/spring-boot/docs/current/reference/html/"))
                .body("description", equalTo("Official Spring Boot reference documentation"))
                .body("createdAt", notNullValue());
        }
    }

    @Nested
    class ValidationRules {

        @Test
        void shouldRejectBookmarkWithMissingTitle() {
            String requestWithoutTitle = """
                {
                    "userId": "user123",
                    "url": "https://example.com",
                    "description": "Missing title"
                }
                """;

            postBookmark(requestWithoutTitle)
                .statusCode(400);
        }

        @Test
        void shouldRejectBookmarkWithMissingUrl() {
            String requestWithoutUrl = """
                {
                    "userId": "user123",
                    "title": "Test Title"
                }
                """;

            postBookmark(requestWithoutUrl)
                .statusCode(400);
        }

        @Test
        void shouldRejectBookmarkWithMissingUserId() {
            String requestWithoutUserId = """
                {
                    "title": "Test Title",
                    "url": "https://example.com"
                }
                """;

            postBookmark(requestWithoutUserId)
                .statusCode(400);
        }

        @Test
        void shouldRejectBookmarkWithInvalidUrl() {
            String requestWithInvalidUrl = validBookmarkJson(
                "user123",
                "Invalid URL Test",
                "not-a-valid-url",
                "Test with invalid URL"
            );

            postBookmark(requestWithInvalidUrl)
                .statusCode(400);
        }
    }

    private ValidatableResponse postBookmark(String bookmarkJson) {
        return given()
                .contentType(ContentType.JSON)
                .body(bookmarkJson)
                .when()
                .post("/bookmarks")
                .then();
    }

    private String validBookmarkJson(String userId, String title, String url, String description) {
        return """
                {
                    "userId": "%s",
                    "title": "%s",
                    "url": "%s",
                    "description": "%s"
                }
                """.formatted(userId, title, url, description);
    }
}