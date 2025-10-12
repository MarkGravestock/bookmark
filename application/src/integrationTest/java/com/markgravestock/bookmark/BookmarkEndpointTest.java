package com.markgravestock.bookmark;

import dasniko.testcontainers.keycloak.KeycloakContainer;
import io.restassured.http.ContentType;
import io.restassured.response.ValidatableResponse;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.junit.jupiter.Container;

import static io.restassured.RestAssured.given;
import static org.apache.http.HttpHeaders.LOCATION;
import static org.hamcrest.Matchers.*;
import static org.apache.http.HttpStatus.*;

public class BookmarkEndpointTest extends IntegrationTest {

    private static final String BOOKMARKS_ENDPOINT = "/bookmarks";
    private static final String USER_BOOKMARKS_ENDPOINT = "/users/%s/bookmarks";

    private static final String KEYCLOAK_REALM = "bookmark";
    private static final String CLIENT_ID = "bookmark-service";
    private static final String CLIENT_SECRET = "bookmark-service-secret";
    private static final String TOKEN_ENDPOINT_PATH = "/realms/" + KEYCLOAK_REALM + "/protocol/openid-connect/token";

    @Container
    static KeycloakContainer keycloakContainer = new KeycloakContainer()
            .withRealmImportFile("keycloak-realm.json");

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