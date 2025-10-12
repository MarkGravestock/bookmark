package com.markgravestock.bookmark.infrastructure.web;

import com.markgravestock.bookmark.IntegrationTest;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.web.server.LocalServerPort;

import static io.restassured.RestAssured.given;
import static org.apache.http.HttpStatus.*;
import static org.hamcrest.Matchers.*;

class BookmarkSecurityTest extends IntegrationTest {

    private static final String BOOKMARKS_ENDPOINT = "/bookmarks";
    private static final String USER_BOOKMARKS_ENDPOINT = "/users/%s/bookmarks";

    @LocalServerPort
    private int port;

    @BeforeEach
    void setUp() {
        RestAssured.port = port;
    }

    @Nested
    class UnauthenticatedAccess {

        @Test
        void should_reject_unauthenticated_get_request() {
            given()
                .when()
                .get(USER_BOOKMARKS_ENDPOINT.formatted("user123"))
                .then()
                .statusCode(SC_UNAUTHORIZED);
        }

        @Test
        void should_reject_unauthenticated_post_request() {
            var bookmarkRequest = """
                {
                    "userId": "user123",
                    "title": "Test Bookmark",
                    "url": "https://example.com"
                }
                """;

            given()
                .contentType(ContentType.JSON)
                .body(bookmarkRequest)
                .when()
                .post(BOOKMARKS_ENDPOINT)
                .then()
                .statusCode(SC_UNAUTHORIZED);
        }
    }

    @Nested
    class ReadOnlyAccess {

        @Test
        void should_allow_read_only_user_to_get_bookmarks() {
            var token = getReadToken();

            given()
                .auth().oauth2(token)
                .when()
                .get(USER_BOOKMARKS_ENDPOINT.formatted("test-user-read"))
                .then()
                .statusCode(SC_OK)
                .contentType(ContentType.JSON);
        }

        @Test
        void should_reject_read_only_user_from_creating_bookmarks() {
            var token = getReadToken();
            var bookmarkRequest = """
                {
                    "userId": "test-user-read",
                    "title": "Test Bookmark",
                    "url": "https://example.com"
                }
                """;

            given()
                .auth().oauth2(token)
                .contentType(ContentType.JSON)
                .body(bookmarkRequest)
                .when()
                .post(BOOKMARKS_ENDPOINT)
                .then()
                .statusCode(SC_FORBIDDEN);
        }
    }

    @Nested
    class WriteAccess {

        @Test
        void should_allow_write_user_to_get_bookmarks() {
            var token = getWriteToken();

            given()
                .auth().oauth2(token)
                .when()
                .get(USER_BOOKMARKS_ENDPOINT.formatted("test-user-write"))
                .then()
                .statusCode(SC_OK)
                .contentType(ContentType.JSON);
        }

        @Test
        void should_allow_write_user_to_create_bookmarks() {
            var token = getWriteToken();
            var bookmarkRequest = """
                {
                    "userId": "test-user-write",
                    "title": "Test Bookmark",
                    "url": "https://example.com"
                }
                """;

            given()
                .auth().oauth2(token)
                .contentType(ContentType.JSON)
                .body(bookmarkRequest)
                .when()
                .post(BOOKMARKS_ENDPOINT)
                .then()
                .statusCode(SC_CREATED);
        }
    }
}
