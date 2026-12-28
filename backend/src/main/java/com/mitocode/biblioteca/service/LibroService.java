package com.mitocode.biblioteca.service;

import com.mitocode.biblioteca.dto.LibroRequest;
import com.mitocode.biblioteca.dto.LibroResponse;
import com.mitocode.biblioteca.entity.Categoria;
import com.mitocode.biblioteca.entity.Libro;
import com.mitocode.biblioteca.exception.ResourceNotFoundException;
import com.mitocode.biblioteca.repository.CategoriaRepository;
import com.mitocode.biblioteca.repository.LibroRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class LibroService {

    private final LibroRepository libroRepository;
    private final CategoriaRepository categoriaRepository;

    public LibroService(LibroRepository libroRepository, CategoriaRepository categoriaRepository) {
        this.libroRepository = libroRepository;
        this.categoriaRepository = categoriaRepository;
    }

    @Transactional(readOnly = true)
    public List<LibroResponse> listar() {
        return libroRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public LibroResponse obtener(Long id) {
        return toResponse(buscar(id));
    }

    @Transactional
    public LibroResponse crear(LibroRequest request) {
        Libro libro = new Libro();
        aplicar(libro, request);
        return toResponse(libroRepository.save(libro));
    }

    @Transactional
    public LibroResponse actualizar(Long id, LibroRequest request) {
        Libro libro = buscar(id);
        aplicar(libro, request);
        return toResponse(libroRepository.save(libro));
    }

    @Transactional
    public void eliminar(Long id) {
        Libro libro = buscar(id);
        libroRepository.delete(libro);
    }

    private Libro buscar(Long id) {
        return libroRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Libro no encontrado: id=" + id));
    }

    private void aplicar(Libro libro, LibroRequest request) {
        Categoria categoria = categoriaRepository.findById(request.categoria().id())
                .orElseThrow(() -> new ResourceNotFoundException("Categoría no encontrada: id=" + request.categoria().id()));
        libro.setTitulo(request.titulo());
        libro.setAutor(request.autor());
        libro.setIsbn(request.isbn());
        libro.setDisponible(request.disponible() == null || request.disponible());
        libro.setCategoria(categoria);
    }

    private LibroResponse toResponse(Libro libro) {
        return new LibroResponse(libro.getId(), libro.getTitulo(), libro.getAutor(),
                libro.getIsbn(), libro.isDisponible(),
                new LibroResponse.CategoriaResumen(libro.getCategoria().getId(), libro.getCategoria().getNombre()));
    }
}
