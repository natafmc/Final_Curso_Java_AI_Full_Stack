package com.mitocode.biblioteca.dto;

public record LibroResponse(
        Long id,
        String titulo,
        String autor,
        String isbn,
        boolean disponible,
        CategoriaResumen categoria
) {
    public record CategoriaResumen(Long id, String nombre) {
    }
}
