package com.mitocode.biblioteca.controller;

import com.mitocode.biblioteca.dto.ReservaRequest;
import com.mitocode.biblioteca.dto.ReservaResponse;
import com.mitocode.biblioteca.service.ReservaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reservas")
public class ReservaController {

    private final ReservaService reservaService;

    public ReservaController(ReservaService reservaService) {
        this.reservaService = reservaService;
    }

    /** Registra una reserva con uno o más libros (ver docs/specs/spec-reserva.md). */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReservaResponse registrar(@Valid @RequestBody ReservaRequest request) {
        return reservaService.registrar(request);
    }

    /** Lista todas las reservas: fecha, cliente y libros reservados. */
    @GetMapping
    public List<ReservaResponse> listar() {
        return reservaService.listar();
    }

    /** Reservas de un cliente específico. */
    @GetMapping("/cliente/{clienteId}")
    public List<ReservaResponse> listarPorCliente(@PathVariable Long clienteId) {
        return reservaService.listarPorCliente(clienteId);
    }

    /** Devuelve los libros de una reserva activa (milla extra: devolución de libros). */
    @PutMapping("/{id}/devolver")
    public ReservaResponse devolver(@PathVariable Long id) {
        return reservaService.devolver(id);
    }
}
