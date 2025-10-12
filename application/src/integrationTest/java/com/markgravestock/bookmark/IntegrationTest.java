package com.markgravestock.bookmark;

import dasniko.testcontainers.keycloak.KeycloakContainer;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.MSSQLServerContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static io.restassured.RestAssured.given;

/**
 * Abstract base class for integration tests with SQL Server and Keycloak containers.
 * Provides common test infrastructure including @SpringBootTest, @Testcontainers,
 * SQL Server container, and Keycloak container setup.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
@ActiveProfiles("test")
public abstract class IntegrationTest {

    private static final String KEYCLOAK_REALM = "bookmark";
    private static final String CLIENT_ID = "bookmark-service";
    private static final String CLIENT_SECRET = "bookmark-service-secret";
    private static final String TOKEN_ENDPOINT_PATH = "/realms/" + KEYCLOAK_REALM + "/protocol/openid-connect/token";

    @LocalServerPort
    private int port;

    @BeforeEach
    void setUpRestAssured() {
        RestAssured.port = port;
    }

    @Container
    @ServiceConnection
    static MSSQLServerContainer<?> sqlServerContainer = new MSSQLServerContainer<>("mcr.microsoft.com/mssql/server:2022-latest")
            .acceptLicense();

    @Container
    static KeycloakContainer keycloakContainer = new KeycloakContainer()
            .withRealmImportFile("keycloak-realm.json");

    @DynamicPropertySource
    static void registerKeycloakProperties(DynamicPropertyRegistry registry) {
        keycloakContainer.start();
        var issuerUri = keycloakContainer.getAuthServerUrl() + "/realms/" + KEYCLOAK_REALM;
        registry.add("spring.security.oauth2.resourceserver.jwt.issuer-uri", () -> issuerUri);
        registry.add("spring.security.oauth2.resourceserver.jwt.jwk-set-uri",
            () -> issuerUri + "/protocol/openid-connect/certs");
    }

    /**
     * Obtain bearer token for user with read-only permissions.
     */
    protected String getReadToken() {
        return obtainAccessToken("test-user-read", "password");
    }

    /**
     * Obtain bearer token for user with read and write permissions.
     */
    protected String getWriteToken() {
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
}
