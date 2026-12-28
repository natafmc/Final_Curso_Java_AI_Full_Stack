package com.mitocode.biblioteca.dto;

public record ClienteResponse(
        Long id,
        String nombres,
        String apellidos,
        String cedula,
        String email
) {
}
