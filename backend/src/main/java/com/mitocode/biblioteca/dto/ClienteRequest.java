package com.mitocode.biblioteca.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record ClienteRequest(
        @NotBlank(message = "los nombres son obligatorios") String nombres,
        @NotBlank(message = "los apellidos son obligatorios") String apellidos,
        @NotBlank(message = "la cédula es obligatoria") String cedula,
        @Email(message = "el email debe ser válido") String email
) {
}
