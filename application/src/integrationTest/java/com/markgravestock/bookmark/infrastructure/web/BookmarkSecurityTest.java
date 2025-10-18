package com.markgravestock.bookmark.infrastructure.web;

import com.markgravestock.bookmark.IntegrationTest;
import dasniko.testcontainers.keycloak.KeycloakContainer;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.junit.jupiter.Container;

import static io.restassured.RestAssured.given;
import static org.apache.http.HttpStatus.*;
import static org.hamcrest.Matchers.*;

class BookmarkSecurityTest extends IntegrationTest {

    private static final String BOOKMARKS_ENDPOINT = "/bookmarks";
    private static final String USER_BOOKMARKS_ENDPOINT = "/users/%s/bookmarks";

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

    @LocalServerPort
    private int port;

    @BeforeEach
    void setUp() {
        RestAssured.port = port;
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
