package com.markgravestock.bookmark;

import com.azure.monitor.opentelemetry.autoconfigure.AzureMonitorAutoConfigure;
import io.opentelemetry.api.OpenTelemetry;
import io.opentelemetry.sdk.autoconfigure.AutoConfiguredOpenTelemetrySdk;
import io.opentelemetry.sdk.autoconfigure.AutoConfiguredOpenTelemetrySdkBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Profile;

@SpringBootApplication
public class BookmarkApplication {

  private static final Logger log = LoggerFactory.getLogger(BookmarkApplication.class);

  public static void main(String[] args) {
    SpringApplication.run(BookmarkApplication.class, args);
  }

  @Bean()
  @Profile("azure")
  public OpenTelemetry azureOpenTelemetry(@Value("${azure.monitor.applicationinsights.connection-string}") String connectionString) {
    AutoConfiguredOpenTelemetrySdkBuilder sdkBuilder = AutoConfiguredOpenTelemetrySdk.builder();
    AzureMonitorAutoConfigure.customize(sdkBuilder, connectionString);
    return sdkBuilder.build().getOpenTelemetrySdk();
  }
}
