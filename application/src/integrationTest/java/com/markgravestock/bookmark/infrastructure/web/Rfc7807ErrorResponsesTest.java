package com.markgravestock.bookmark.infrastructure.web;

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
import static org.apache.http.HttpStatus.*;
import static org.hamcrest.Matchers.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
class Rfc7807ErrorResponsesTest {

    private static final String BOOKMARKS_ENDPOINT = "/bookmarks";
    private static final String PROBLEM_TYPE_BASE = "https://bookmark-api.example.com/problems/";
    private static final String BOOKMARK_NOT_FOUND_TYPE = PROBLEM_TYPE_BASE + "bookmark-not-found";
    private static final String INVALID_BOOKMARK_DATA_TYPE = PROBLEM_TYPE_BASE + "invalid-bookmark-data";
    private static final String DUPLICATE_BOOKMARK_TYPE = PROBLEM_TYPE_BASE + "duplicate-bookmark";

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
    void should_return_rfc7807_problem_detail_for_bookmark_not_found() {
        given()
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
        given()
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