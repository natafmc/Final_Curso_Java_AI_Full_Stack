package com.mitocode.biblioteca.dto;

public record CategoriaResponse(
        Long id,
        String nombre,
        String descripcion,
        boolean estado
) {
}
