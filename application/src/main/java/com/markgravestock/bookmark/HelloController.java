package com.markgravestock.bookmark;

import java.time.LocalDateTime;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public final class HelloController {

    private static final String HELLO_MESSAGE = "Hello";

    @GetMapping(value = "/hello", produces = MediaType.TEXT_PLAIN_VALUE)
    public String hello() {
        return HELLO_MESSAGE + " " + LocalDateTime.now();
    }
}
