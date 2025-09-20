package com.markgravestock.bookmark;

import com.markgravestock.bookmark.domain.BookmarkRepository;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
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

}
