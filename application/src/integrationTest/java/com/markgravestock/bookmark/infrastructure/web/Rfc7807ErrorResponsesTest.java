package com.markgravestock.bookmark.infrastructure.web;

import com.markgravestock.bookmark.IntegrationTest;
import dasniko.testcontainers.keycloak.KeycloakContainer;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.junit.jupiter.Container;

import static io.restassured.RestAssured.given;
import static org.apache.http.HttpStatus.*;
import static org.hamcrest.Matchers.*;

class Rfc7807ErrorResponsesTest extends IntegrationTest {

    private static final String BOOKMARKS_ENDPOINT = "/bookmarks";
    private static final String PROBLEM_TYPE_BASE = "https://bookmark-api.example.com/problems/";
    private static final String BOOKMARK_NOT_FOUND_TYPE = PROBLEM_TYPE_BASE + "bookmark-not-found";
    private static final String INVALID_BOOKMARK_DATA_TYPE = PROBLEM_TYPE_BASE + "invalid-bookmark-data";
    private static final String DUPLICATE_BOOKMARK_TYPE = PROBLEM_TYPE_BASE + "duplicate-bookmark";

    private static final String KEYCLOAK_REALM = "bookmark";
    private static final String CLIENT_ID = "bookmark-service";
    private static final String CLIENT_SECRET = "bookmark-service-secret";
    private static final String TOKEN_ENDPOINT_PATH = "/realms/" + KEYCLOAK_REALM + "/protocol/openid-connect/token";

    @Container
    static KeycloakContainer keycloakContainer = new KeycloakContainer()
            .withRealmImportFile("bookmark-realm.json");

    @DynamicPropertySource
    static void registerKeycloakProperties(DynamicPropertyRegistry registry) {
        var issuerUri = keycloakContainer.getAuthServerUrl() + "/realms/" + KEYCLOAK_REALM;
        registry.add("spring.security.oauth2.resourceserver.jwt.issuer-uri", () -> issuerUri);
        registry.add("spring.security.oauth2.resourceserver.jwt.jwk-set-uri",
            () -> issuerUri + "/protocol/openid-connect/certs");
    }

    private String getReadToken() {
        return obtainAccessToken("test-user-read", "password");
    }

    private String getWriteToken() {
        return obtainAccessToken("test-user-write", "password");
    }

    private String obtainAccessToken(String username, String password) {
        var tokenEndpoint = keycloakContainer.getAuthServerUrl() + TOKEN_ENDPOINT_PATH;

        return given()
                .contentType(ContentType.URLENC)
                .formParam("grant_type", "password")
                .formParam("client_id", CLIENT_ID)
                .formParam("client_secret", CLIENT_SECRET)
                .formParam("username", username)
                .formParam("password", password)
                .when()
                .post(tokenEndpoint)
                .then()
                .statusCode(200)
                .extract()
                .path("access_token");
    }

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