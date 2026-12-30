package com.mitocode.biblioteca.dto;

import java.time.LocalDate;
import java.util.List;

public record ReservaResponse(
        Long id,
        LocalDate fechaReserva,
        LocalDate fechaDevolucion,
        String estado,
        ClienteResumen cliente,
        List<DetalleReservaResponse> detalles
) {
    public record ClienteResumen(Long id, String nombres, String apellidos, String cedula, String email) {
    }

    public record DetalleReservaResponse(Long id, LibroResumen libro) {
    }

    public record LibroResumen(Long id, String titulo, String autor, String isbn, boolean disponible) {
    }
}
