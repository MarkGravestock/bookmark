package com.markgravestock.bookmark;

import dasniko.testcontainers.keycloak.KeycloakContainer;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.ApplicationContextInitializer;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.core.env.MapPropertySource;
import org.testcontainers.containers.MSSQLServerContainer;
import org.testcontainers.utility.DockerImageName;

import java.util.Map;

/**
 * Test application that starts the Spring Boot application with Testcontainers.
 *
 * This is useful for local development when you want to run the application
 * with real containerized dependencies (SQL Server and Keycloak) without
 * needing to install and configure them locally.
 *
 * Usage:
 * 1. Run this class directly from your IDE, or
 * 2. Run: ./gradlew :application:bootTestRun
 *
 * The application will start on a random port with:
 * - SQL Server container (automatically migrated with Flyway)
 * - Keycloak container with bookmark realm pre-configured
 *
 * Test users available:
 * - Username: test-user-read, Password: password (read_bookmarks role)
 * - Username: test-user-write, Password: password (read_bookmarks, write_bookmarks roles)
 *
 * Container URLs will be printed to the console on startup.
 */
public class TestApplication {

    private static final KeycloakContainer KEYCLOAK_CONTAINER = new KeycloakContainer()
        .withRealmImportFile("bookmark-realm.json");

    public static void main(String[] args) {
        KEYCLOAK_CONTAINER.start();

        // Use port 8081 to avoid conflict with Keycloak admin console
        // (Keycloak container maps its internal port 8080 to a random host port)
        System.setProperty("server.port", "8081");

        SpringApplication
            .from(BookmarkApplication::main)
            .with(TestcontainersConfiguration.class)
            .with(KeycloakPropertiesInitializer.class)
            .run(args);
    }

    /**
     * Initializer to set Keycloak properties before the application context is created.
     * This ensures the JwtDecoder bean can be created with the correct configuration.
     */
    static class KeycloakPropertiesInitializer implements ApplicationContextInitializer<ConfigurableApplicationContext> {
        @Override
        public void initialize(ConfigurableApplicationContext applicationContext) {
            var issuerUri = KEYCLOAK_CONTAINER.getAuthServerUrl() + "/realms/bookmark";
            var jwkSetUri = issuerUri + "/protocol/openid-connect/certs";

            Map<String, Object> properties = Map.of(
                "spring.security.oauth2.resourceserver.jwt.issuer-uri", issuerUri,
                "spring.security.oauth2.resourceserver.jwt.jwk-set-uri", jwkSetUri
            );

            applicationContext.getEnvironment()
                .getPropertySources()
                .addFirst(new MapPropertySource("testcontainers-keycloak", properties));

            System.out.println("\n=== Testcontainers Started ===");
            System.out.println("Keycloak Admin Console: " + KEYCLOAK_CONTAINER.getAuthServerUrl() + "/admin");
            System.out.println("Keycloak Admin User: admin / admin");
            System.out.println("Keycloak Realm: bookmark");
            System.out.println("Test Users:");
            System.out.println("  - test-user-read / password (read_bookmarks)");
            System.out.println("  - test-user-write / password (read_bookmarks, write_bookmarks)");
            System.out.println("================================\n");
        }
    }

    /**
     * Configuration class that defines the Testcontainers to be used.
     * The @ServiceConnection annotation automatically configures Spring Boot
     * to connect to these containers.
     */
    @TestConfiguration(proxyBeanMethods = false)
    static class TestcontainersConfiguration {

        /**
         * SQL Server container for the database.
         * Uses @ServiceConnection to automatically configure:
         * - spring.datasource.url
         * - spring.datasource.username
         * - spring.datasource.password
         */
        @Bean
        @ServiceConnection
        MSSQLServerContainer<?> sqlServerContainer() {
            return new MSSQLServerContainer<>(DockerImageName.parse("mcr.microsoft.com/mssql/server:2022-latest"))
                .acceptLicense();
        }

        /**
         * Keycloak container for OAuth2 authentication.
         * The container is started in main() before the application context is created
         * to ensure the JwtDecoder can be configured with the correct URLs.
         */
        @Bean
        KeycloakContainer keycloakContainer() {
            return KEYCLOAK_CONTAINER;
        }
    }
}
