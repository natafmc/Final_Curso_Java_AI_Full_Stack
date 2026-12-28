package com.mitocode.biblioteca.dto;

import jakarta.validation.constraints.NotBlank;

public record CategoriaRequest(
        @NotBlank(message = "el nombre es obligatorio") String nombre,
        String descripcion,
        Boolean estado
) {
}
