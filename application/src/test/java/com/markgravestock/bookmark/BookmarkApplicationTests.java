package com.markgravestock.bookmark;

import com.markgravestock.bookmark.domain.BookmarkRepository;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@SpringBootTest
@ActiveProfiles("test")
class BookmarkApplicationTests {

  @MockitoBean
  private BookmarkRepository bookmarkRepository;

  @Test
  void contextLoads() {
  }

  @Configuration
  @EnableWebSecurity
  static class TestSecurityConfiguration {
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
      http.authorizeHttpRequests(authorize -> authorize.anyRequest().permitAll());
      http.csrf(AbstractHttpConfigurer::disable);
      return http.build();
    }
  }

}
