package com.mitocode.biblioteca.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.Valid;

public record LibroRequest(
        @NotBlank(message = "el título es obligatorio") String titulo,
        @NotBlank(message = "el autor es obligatorio") String autor,
        @NotBlank(message = "el isbn es obligatorio") String isbn,
        Boolean disponible,
        @NotNull(message = "la categoría es obligatoria") @Valid CategoriaRef categoria
) {
    public record CategoriaRef(@NotNull(message = "el id de categoría es obligatorio") @Positive Long id) {
    }
}
