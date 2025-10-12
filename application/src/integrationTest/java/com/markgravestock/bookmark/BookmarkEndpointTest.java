package com.markgravestock.bookmark;

import io.restassured.response.ValidatableResponse;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.apache.http.HttpHeaders.LOCATION;
import static org.hamcrest.Matchers.*;
import static org.apache.http.HttpStatus.*;

public class BookmarkEndpointTest extends IntegrationTest {

    private static final String BOOKMARKS_ENDPOINT = "/bookmarks";
    private static final String USER_BOOKMARKS_ENDPOINT = "/users/%s/bookmarks";

    @Nested
    class CreatingBookmarks {

        @Test
        void shouldCreateValidBookmark() {
            var validBookmarkRequest = validBookmarkJson(
                "user123",
                "Spring Boot Documentation",
                "https://docs.spring.io/spring-boot/docs/current/reference/html/",
                "Official Spring Boot reference documentation"
            );

            postBookmark(validBookmarkRequest, getWriteToken())
                .statusCode(SC_CREATED)
                .header(LOCATION, matchesPattern(".*bookmarks/\\d+"))
                .body(emptyOrNullString());
        }
    }

    @Nested
    class ValidationRules {

        @Test
        void shouldRejectBookmarkWithMissingTitle() {
            var requestWithoutTitle = """
                {
                    "userId": "user123",
                    "url": "https://example.com",
                    "description": "Missing title"
                }
                """;

            postBookmark(requestWithoutTitle, getWriteToken())
                .statusCode(SC_BAD_REQUEST);
        }

        @Test
        void shouldRejectBookmarkWithMissingUrl() {
            var requestWithoutUrl = """
                {
                    "userId": "user123",
                    "title": "Test Title"
                }
                """;

            postBookmark(requestWithoutUrl, getWriteToken())
                .statusCode(SC_BAD_REQUEST);
        }

        @Test
        void shouldRejectBookmarkWithMissingUserId() {
            var requestWithoutUserId = """
                {
                    "title": "Test Title",
                    "url": "https://example.com"
                }
                """;

            postBookmark(requestWithoutUserId, getWriteToken())
                .statusCode(SC_BAD_REQUEST);
        }

        @Test
        void shouldRejectBookmarkWithInvalidUrl() {
            var requestWithInvalidUrl = validBookmarkJson(
                "user123",
                "Invalid URL Test",
                "not-a-valid-url",
                "Test with invalid URL"
            );

            postBookmark(requestWithInvalidUrl, getWriteToken())
                .statusCode(SC_BAD_REQUEST);
        }
    }

    @Nested
    class RetrievingBookmarks {

        @Test
        void shouldReturnAllBookmarksForUser() {
            var userId = "user456";
            var writeToken = getWriteToken();

            var firstBookmark = validBookmarkJson(
                userId,
                "First Bookmark",
                "https://example1.com",
                "First bookmark description"
            );

            var secondBookmark = validBookmarkJson(
                userId,
                "Second Bookmark",
                "https://example2.com",
                "Second bookmark description"
            );

            postBookmark(firstBookmark, writeToken).statusCode(SC_CREATED);
            postBookmark(secondBookmark, writeToken).statusCode(SC_CREATED);

            given()
                .auth().oauth2(getReadToken())
                .when()
                .get(USER_BOOKMARKS_ENDPOINT.formatted(userId))
                .then()
                .statusCode(SC_OK)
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
            var userId = "user_with_no_bookmarks";

            given()
                .auth().oauth2(getReadToken())
                .when()
                .get(USER_BOOKMARKS_ENDPOINT.formatted(userId))
                .then()
                .statusCode(SC_OK)
                .body("size()", equalTo(0));
        }
    }

    private ValidatableResponse postBookmark(String bookmarkJson, String token) {
        return given()
                .auth().oauth2(token)
                .contentType(io.restassured.http.ContentType.JSON)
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