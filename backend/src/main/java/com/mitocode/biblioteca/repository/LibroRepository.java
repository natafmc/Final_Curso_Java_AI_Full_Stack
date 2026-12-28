package com.mitocode.biblioteca.repository;

import com.mitocode.biblioteca.entity.Libro;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface LibroRepository extends JpaRepository<Libro, Long> {

    /**
     * Lectura con bloqueo pesimista de escritura: evita que dos reservas
     * concurrentes sobre el mismo libro lo marquen no disponible a la vez
     * (regla R2/R4 de docs/specs/spec-reserva.md).
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT l FROM Libro l WHERE l.id = :id")
    Optional<Libro> findByIdParaReserva(@Param("id") Long id);
}
