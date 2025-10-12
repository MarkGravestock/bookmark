package com.markgravestock.bookmark.infrastructure.web;

import com.markgravestock.bookmark.IntegrationTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.apache.http.HttpStatus.*;
import static org.hamcrest.Matchers.*;

class Rfc7807ErrorResponsesTest extends IntegrationTest {

    private static final String BOOKMARKS_ENDPOINT = "/bookmarks";
    private static final String PROBLEM_TYPE_BASE = "https://bookmark-api.example.com/problems/";
    private static final String BOOKMARK_NOT_FOUND_TYPE = PROBLEM_TYPE_BASE + "bookmark-not-found";
    private static final String INVALID_BOOKMARK_DATA_TYPE = PROBLEM_TYPE_BASE + "invalid-bookmark-data";
    private static final String DUPLICATE_BOOKMARK_TYPE = PROBLEM_TYPE_BASE + "duplicate-bookmark";

    @Test
    void should_return_rfc7807_problem_detail_for_bookmark_not_found() {
        given()
            .auth().oauth2(getReadToken())
            .when()
            .get(BOOKMARKS_ENDPOINT + "/999")
            .then()
            .statusCode(SC_NOT_FOUND)
            .contentType(ContentType.JSON)
            .body("type", equalTo(BOOKMARK_NOT_FOUND_TYPE))
            .body("title", equalTo("Bookmark Not Found"))
            .body("status", equalTo(SC_NOT_FOUND))
            .body("detail", containsString("Bookmark with ID 999 not found"))
            .body("instance", notNullValue())
            .body("timestamp", notNullValue())
            .body("bookmarkId", equalTo(999));
    }

    @Test
    void should_return_rfc7807_problem_detail_for_invalid_bookmark_data() {
        given()
            .auth().oauth2(getWriteToken())
            .contentType(ContentType.JSON)
            .body("""
                {
                    "title": "",
                    "url": "https://example.com",
                    "userId": "user123"
                }
                """)
            .when()
            .post(BOOKMARKS_ENDPOINT)
            .then()
            .statusCode(SC_BAD_REQUEST)
            .contentType(ContentType.JSON)
            .body("type", equalTo(INVALID_BOOKMARK_DATA_TYPE))
            .body("title", equalTo("Invalid Bookmark Data"))
            .body("status", equalTo(SC_BAD_REQUEST))
            .body("detail", containsString("Invalid title"))
            .body("instance", notNullValue())
            .body("timestamp", notNullValue())
            .body("fieldName", equalTo("title"));
    }

    @Test
    void should_return_rfc7807_problem_detail_for_invalid_url() {
        given()
            .auth().oauth2(getWriteToken())
            .contentType(ContentType.JSON)
            .body("""
                {
                    "title": "Valid Title",
                    "url": "not-a-valid-url",
                    "userId": "user123"
                }
                """)
            .when()
            .post(BOOKMARKS_ENDPOINT)
            .then()
            .statusCode(SC_BAD_REQUEST)
            .contentType(ContentType.JSON)
            .body("type", equalTo(INVALID_BOOKMARK_DATA_TYPE))
            .body("title", equalTo("Invalid Bookmark Data"))
            .body("status", equalTo(SC_BAD_REQUEST))
            .body("detail", containsString("Invalid url"))
            .body("instance", notNullValue())
            .body("timestamp", notNullValue())
            .body("fieldName", equalTo("url"));
    }

    @Test
    void should_return_rfc7807_problem_detail_for_duplicate_bookmark() {
        var writeToken = getWriteToken();

        given()
            .auth().oauth2(writeToken)
            .contentType(ContentType.JSON)
            .body("""
                {
                    "title": "Example",
                    "url": "https://example.com",
                    "userId": "user123"
                }
                """)
            .when()
            .post(BOOKMARKS_ENDPOINT)
            .then()
            .statusCode(SC_CREATED);

        given()
            .auth().oauth2(writeToken)
            .contentType(ContentType.JSON)
            .body("""
                {
                    "title": "Example Duplicate",
                    "url": "https://example.com",
                    "userId": "user123"
                }
                """)
            .when()
            .post(BOOKMARKS_ENDPOINT)
            .then()
            .statusCode(SC_CONFLICT)
            .contentType(ContentType.JSON)
            .body("type", equalTo(DUPLICATE_BOOKMARK_TYPE))
            .body("title", equalTo("Duplicate Bookmark"))
            .body("status", equalTo(SC_CONFLICT))
            .body("detail", containsString("already exists"))
            .body("instance", notNullValue())
            .body("timestamp", notNullValue())
            .body("url", equalTo("https://example.com"))
            .body("userId", equalTo("user123"));
    }
}