package com.markgravestock.bookmark;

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

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
public class BookmarkEndpointSimpleTest {

    @LocalServerPort
    private int port;

    @BeforeEach
    void setUp() {
        RestAssured.port = port;
    }

  @Container
  @ServiceConnection
  static MSSQLServerContainer<?> mssqlContainer = new MSSQLServerContainer<>("mcr.microsoft.com/mssql/server:2022-latest")
      .acceptLicense();

  @Test
    void shouldReturnNotFoundWhenBookmarkEndpointDoesNotExist() {
        String bookmarkRequest = """
                {
                    "userId": "user123",
                    "title": "Spring Boot Documentation",
                    "url": "https://docs.spring.io/spring-boot/docs/current/reference/html/",
                    "description": "Official Spring Boot reference documentation"
                }
                """;

        given()
                .contentType(ContentType.JSON)
                .body(bookmarkRequest)
                .when()
                .post("/bookmarks")
                .then()
                .statusCode(404);
    }
}