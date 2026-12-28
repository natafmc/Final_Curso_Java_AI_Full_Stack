package com.mitocode.biblioteca.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.List;

public record ReservaRequest(
        @NotNull(message = "el cliente es obligatorio") @Valid ClienteRef cliente,
        @NotNull(message = "los detalles son obligatorios")
        @NotEmpty(message = "la reserva debe tener al menos un libro")
        List<@Valid DetalleReservaRef> detalles
) {
    public record ClienteRef(@NotNull(message = "el id de cliente es obligatorio") @Positive Long id) {
    }

    public record DetalleReservaRef(
            @NotNull(message = "el libro es obligatorio") @Valid LibroRef libro
    ) {
    }

    public record LibroRef(@NotNull(message = "el id de libro es obligatorio") @Positive Long id) {
    }
}
