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
                .header("Location", matchesPattern(".*bookmarks/\\d+"))
                .body(emptyOrNullString());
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

    @Nested
    class RetrievingBookmarks {

        @Test
        void shouldReturnAllBookmarksForUser() {
            String userId = "user456";

            String firstBookmark = validBookmarkJson(
                userId,
                "First Bookmark",
                "https://example1.com",
                "First bookmark description"
            );

            String secondBookmark = validBookmarkJson(
                userId,
                "Second Bookmark",
                "https://example2.com",
                "Second bookmark description"
            );

            postBookmark(firstBookmark).statusCode(201);
            postBookmark(secondBookmark).statusCode(201);

            given()
                .when()
                .get("/users/" + userId + "/bookmarks")
                .then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .body("size()", equalTo(2))
                .body("[0].userId", equalTo(userId))
                .body("[0].title", equalTo("First Bookmark"))
                .body("[0].url", equalTo("https://example1.com"))
                .body("[1].userId", equalTo(userId))
                .body("[1].title", equalTo("Second Bookmark"))
                .body("[1].url", equalTo("https://example2.com"));
        }

        @Test
        void shouldReturnEmptyListWhenUserHasNoBookmarks() {
            String userId = "user_with_no_bookmarks";

            given()
                .when()
                .get("/users/" + userId + "/bookmarks")
                .then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .body("size()", equalTo(0));
        }
    }

    @Nested
    class OpenApiDocumentation {

        @Test
        void shouldProvideOpenApiSpecification() {
            given()
                .when()
                .get("/v3/api-docs")
                .then()
                .statusCode(200)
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
                .statusCode(200)
                .contentType("text/html");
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