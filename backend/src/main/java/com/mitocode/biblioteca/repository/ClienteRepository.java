package com.mitocode.biblioteca.repository;

import com.mitocode.biblioteca.entity.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {
}
