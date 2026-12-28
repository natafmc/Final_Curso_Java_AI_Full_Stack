package com.mitocode.biblioteca.controller;

import com.mitocode.biblioteca.dto.ReservaRequest;
import com.mitocode.biblioteca.dto.ReservaResponse;
import com.mitocode.biblioteca.exception.GlobalExceptionHandler;
import com.mitocode.biblioteca.service.ReservaService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.standaloneSetup;

/**
 * Pruebas del contrato HTTP de POST /api/reservas (ver docs/specs/spec-reserva.md §4.1).
 * Usa MockMvc standalone con el control global de excepciones real.
 */
@ExtendWith(MockitoExtension.class)
class ReservaControllerTest {

    @Mock
    private ReservaService reservaService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = standaloneSetup(new ReservaController(reservaService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void registrarValido_Devuelve201() throws Exception {
        ReservaResponse response = new ReservaResponse(
                10L,
                LocalDate.now(),
                new ReservaResponse.ClienteResumen(1L, "Ana", "Pérez", "1712345678", "ana@mail.com"),
                List.of(new ReservaResponse.DetalleReservaResponse(
                        100L, new ReservaResponse.LibroResumen(3L, "Clean Code", "R. Martin", "9780132350884", false))));
        when(reservaService.registrar(any())).thenReturn(response);

        mockMvc.perform(post("/api/reservas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"cliente":{"id":1},"detalles":[{"libro":{"id":3}}]}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.cliente.nombres").value("Ana"))
                .andExpect(jsonPath("$.detalles[0].libro.titulo").value("Clean Code"));
    }

    @Test
    void registrarSinDetalles_Devuelve400() throws Exception {
        mockMvc.perform(post("/api/reservas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"cliente":{"id":1},"detalles":[]}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors.detalles").exists());
    }

    @Test
    void registrarSinCliente_Devuelve400() throws Exception {
        mockMvc.perform(post("/api/reservas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"detalles":[{"libro":{"id":3}}]}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.cliente").exists());
    }

    @Test
    void registrarJsonInvalido_Devuelve400() throws Exception {
        mockMvc.perform(post("/api/reservas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"cliente\":{\"id\":},\"detalles\":[]}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void registrarClienteSinId_Devuelve400() throws Exception {
        mockMvc.perform(post("/api/reservas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"cliente":{},"detalles":[{"libro":{"id":3}}]}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors['cliente.id']").exists());
    }

    @Test
    void registrarLibroSinIdEnDetalle_Devuelve400() throws Exception {
        mockMvc.perform(post("/api/reservas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"cliente":{"id":1},"detalles":[{"libro":{}}]}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors['detalles[0].libro.id']").exists());
    }

    @Test
    void registrarLibroNuloEnDetalle_Devuelve400() throws Exception {
        mockMvc.perform(post("/api/reservas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"cliente":{"id":1},"detalles":[{"libro":null}]}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors").exists());
    }
}
