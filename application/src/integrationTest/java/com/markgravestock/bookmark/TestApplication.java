package com.markgravestock.bookmark;

import dasniko.testcontainers.keycloak.KeycloakContainer;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.testcontainers.containers.MSSQLServerContainer;
import org.testcontainers.utility.DockerImageName;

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

    public static void main(String[] args) {
        SpringApplication
            .from(BookmarkApplication::main)
            .with(TestcontainersConfiguration.class)
            .run(args);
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
         * Automatically imports the bookmark realm with pre-configured:
         * - Roles: read_bookmarks, write_bookmarks
         * - Users: test-user-read, test-user-write
         * - Client: bookmark-service
         *
         * Note: Keycloak needs additional manual configuration via
         * @DynamicPropertySource or application-test.properties because
         * @ServiceConnection doesn't yet support Keycloak auto-configuration.
         */
        @Bean
        KeycloakContainer keycloakContainer() {
            var container = new KeycloakContainer()
                .withRealmImportFile("keycloak-realm.json");

            container.start();

            // Print connection details for manual testing
            System.out.println("\n=== Testcontainers Started ===");
            System.out.println("Keycloak Admin Console: " + container.getAuthServerUrl() + "/admin");
            System.out.println("Keycloak Admin User: admin / admin");
            System.out.println("Keycloak Realm: bookmark");
            System.out.println("Test Users:");
            System.out.println("  - test-user-read / password (read_bookmarks)");
            System.out.println("  - test-user-write / password (read_bookmarks, write_bookmarks)");
            System.out.println("================================\n");

            // Set system properties for Spring Boot to pick up
            System.setProperty("spring.security.oauth2.resourceserver.jwt.issuer-uri",
                container.getAuthServerUrl() + "/realms/bookmark");
            System.setProperty("spring.security.oauth2.resourceserver.jwt.jwk-set-uri",
                container.getAuthServerUrl() + "/realms/bookmark/protocol/openid-connect/certs");

            return container;
        }
    }
}
