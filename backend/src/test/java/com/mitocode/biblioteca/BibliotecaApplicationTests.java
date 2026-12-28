package com.mitocode.biblioteca;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/** Verifica que el contexto Spring (entidades, repositories, services, controllers) carga completo. */
@SpringBootTest
@ActiveProfiles("test")
class BibliotecaApplicationTests {

    @Test
    void contextLoads() {
    }
}
