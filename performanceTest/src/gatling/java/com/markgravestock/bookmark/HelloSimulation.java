package com.markgravestock.bookmark;

import io.gatling.javaapi.core.*;
import io.gatling.javaapi.http.*;
import java.time.Duration;

import static io.gatling.javaapi.core.CoreDsl.*;
import static io.gatling.javaapi.http.HttpDsl.*;

public class HelloSimulation extends Simulation {

  private final String baseUrl = System.getProperty("BASE_URL", "http://localhost:8080");

  private final HttpProtocolBuilder httpProtocol = http
      .baseUrl(baseUrl)
      .acceptHeader("text/plain");

  private final ScenarioBuilder scn = scenario("Hello endpoint load")
      // 10 users will each perform 100 requests -> 1000 total requests
      .repeat(100).on(
          exec(
              http("GET /hello")
                  .get("/hello")
                  .check(status().is(200))
          ).pause(Duration.ofMillis(100))
      );

  {
    setUp(
        scn.injectOpen(atOnceUsers(50))
    ).protocols(httpProtocol);
  }
}