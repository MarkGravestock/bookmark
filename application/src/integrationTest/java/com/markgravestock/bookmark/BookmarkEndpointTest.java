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
import static org.apache.http.HttpHeaders.LOCATION;
import static org.hamcrest.Matchers.*;
import static org.apache.http.HttpStatus.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
public class BookmarkEndpointTest {

    private static final String BOOKMARKS_ENDPOINT = "/bookmarks";
    private static final String USER_BOOKMARKS_ENDPOINT = "/users/%s/bookmarks";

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
                .statusCode(SC_CREATED)
                .header(LOCATION, matchesPattern(".*bookmarks/\\d+"))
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
                .statusCode(SC_BAD_REQUEST);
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
                .statusCode(SC_BAD_REQUEST);
        }

        @Test
        void
         shouldRejectBookmarkWithMissingUserId() {
            String requestWithoutUserId = """
                {
                    "title": "Test Title",
                    "url": "https://example.com"
                }
                """;

            postBookmark(requestWithoutUserId)
                .statusCode(SC_BAD_REQUEST);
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
                .statusCode(SC_BAD_REQUEST);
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

            postBookmark(firstBookmark).statusCode(SC_CREATED);
            postBookmark(secondBookmark).statusCode(SC_CREATED);

            given()
                .when()
                .get(USER_BOOKMARKS_ENDPOINT.formatted(userId))
                .then()
                .statusCode(SC_OK)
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
                .get(USER_BOOKMARKS_ENDPOINT.formatted(userId))
                .then()
                .statusCode(SC_OK)
                .contentType(ContentType.JSON)
                .body("size()", equalTo(0));
        }
    }

    private ValidatableResponse postBookmark(String bookmarkJson) {
        return given()
                .contentType(ContentType.JSON)
                .body(bookmarkJson)
                .when()
                .post(BOOKMARKS_ENDPOINT)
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