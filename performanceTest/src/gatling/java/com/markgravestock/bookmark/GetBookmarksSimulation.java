package com.markgravestock.bookmark;

import io.gatling.javaapi.core.*;
import io.gatling.javaapi.http.*;
import java.time.Duration;

import static io.gatling.javaapi.core.CoreDsl.*;
import static io.gatling.javaapi.http.HttpDsl.*;

public class GetBookmarksSimulation extends Simulation {

  private final String baseUrl = System.getProperty("BASE_URL", "http://localhost:8080");

  private final HttpProtocolBuilder httpProtocol = http
      .baseUrl(baseUrl)
      .acceptHeader("application/json");

  private final ScenarioBuilder scn = scenario("Hello endpoint load")
      .repeat(1000).on(
          exec(
              http("GET /users/markg/bookmarks")
                  .get("/users/markg/bookmarks")
                  .check(status().is(200))
          ).pause(Duration.ofMillis(1))
      );

  {
    setUp(
        scn.injectOpen(atOnceUsers(100))
    ).protocols(httpProtocol);
  }
}