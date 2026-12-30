package com.mitocode.biblioteca.service;

import com.mitocode.biblioteca.dto.ReservaRequest;
import com.mitocode.biblioteca.dto.ReservaResponse;
import com.mitocode.biblioteca.entity.Categoria;
import com.mitocode.biblioteca.entity.Cliente;
import com.mitocode.biblioteca.entity.DetalleReserva;
import com.mitocode.biblioteca.entity.Libro;
import com.mitocode.biblioteca.entity.Reserva;
import com.mitocode.biblioteca.exception.BusinessException;
import com.mitocode.biblioteca.exception.ResourceNotFoundException;
import com.mitocode.biblioteca.repository.ClienteRepository;
import com.mitocode.biblioteca.repository.LibroRepository;
import com.mitocode.biblioteca.repository.ReservaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReservaServiceTest {

    @Mock
    private ReservaRepository reservaRepository;
    @Mock
    private ClienteRepository clienteRepository;
    @Mock
    private LibroRepository libroRepository;

    private ReservaService reservaService;

    private Cliente cliente;
    private Libro libro1;
    private Libro libro2;

    @BeforeEach
    void setUp() {
        reservaService = new ReservaService(reservaRepository, clienteRepository, libroRepository);

        cliente = new Cliente();
        cliente.setId(1L);
        cliente.setNombres("Ana");
        cliente.setApellidos("Pérez");
        cliente.setCedula("1712345678");
        cliente.setEmail("ana@mail.com");

        libro1 = libro(3L, "Clean Code");
        libro2 = libro(7L, "El Príncipe");
    }

    private Libro libro(Long id, String titulo) {
        Libro l = new Libro();
        l.setId(id);
        l.setTitulo(titulo);
        l.setAutor("Autor");
        l.setIsbn("ISBN-" + id);
        l.setDisponible(true);
        Categoria cat = new Categoria();
        cat.setId(1L);
        cat.setNombre("Programación");
        l.setCategoria(cat);
        return l;
    }

    private ReservaRequest request(List<Long> libroIds) {
        return new ReservaRequest(
                new ReservaRequest.ClienteRef(1L),
                libroIds.stream()
                        .map(id -> new ReservaRequest.DetalleReservaRef(new ReservaRequest.LibroRef(id)))
                        .toList());
    }

    @Test
    void registrarReservaValida_CreaReserva_Y_MarcaLibrosNoDisponibles() {
        when(clienteRepository.findById(1L)).thenReturn(Optional.of(cliente));
        when(libroRepository.findByIdParaReserva(3L)).thenReturn(Optional.of(libro1));
        when(libroRepository.findByIdParaReserva(7L)).thenReturn(Optional.of(libro2));
        when(reservaRepository.save(any(Reserva.class))).thenAnswer(inv -> {
            Reserva r = inv.getArgument(0);
            r.setId(10L);
            return r;
        });

        ReservaResponse response = reservaService.registrar(request(List.of(3L, 7L)));

        assertNotNull(response.id());
        assertEquals(LocalDate.now(), response.fechaReserva());
        assertEquals(1L, response.cliente().id());
        assertEquals("Ana", response.cliente().nombres());
        assertEquals(2, response.detalles().size());

        // R2/R4: ambos libros quedan no disponibles
        assertFalse(libro1.isDisponible());
        assertFalse(libro2.isDisponible());

        // La reserva se guardó con los detalles asociados
        ArgumentCaptor<Reserva> captor = ArgumentCaptor.forClass(Reserva.class);
        verify(reservaRepository).save(captor.capture());
        assertEquals(2, captor.getValue().getDetalles().size());
    }

    @Test
    void registrarReserva_ClienteNoExiste_Lanza404() {
        when(clienteRepository.findById(99L)).thenReturn(Optional.empty());

        ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class,
                () -> reservaService.registrar(new ReservaRequest(
                        new ReservaRequest.ClienteRef(99L),
                        List.of(new ReservaRequest.DetalleReservaRef(new ReservaRequest.LibroRef(3L))))));

        assertTrue(ex.getMessage().contains("Cliente no encontrado"));
        verify(reservaRepository, never()).save(any());
    }

    @Test
    void registrarReserva_LibroNoExiste_Lanza404() {
        when(clienteRepository.findById(1L)).thenReturn(Optional.of(cliente));
        when(libroRepository.findByIdParaReserva(404L)).thenReturn(Optional.empty());

        ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class,
                () -> reservaService.registrar(request(List.of(404L))));

        assertTrue(ex.getMessage().contains("Libro no encontrado"));
        verify(reservaRepository, never()).save(any());
    }

    @Test
    void registrarReserva_LibroNoDisponible_Lanza409() {
        libro1.setDisponible(false);
        when(clienteRepository.findById(1L)).thenReturn(Optional.of(cliente));
        when(libroRepository.findByIdParaReserva(3L)).thenReturn(Optional.of(libro1));

        BusinessException ex = assertThrows(BusinessException.class,
                () -> reservaService.registrar(request(List.of(3L))));

        assertTrue(ex.getMessage().contains("no disponible"));
        verify(reservaRepository, never()).save(any());
    }

    @Test
    void listarPorCliente_ClienteNoExiste_Lanza404() {
        when(clienteRepository.existsById(99L)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () -> reservaService.listarPorCliente(99L));
    }

    // ---- Tests de devolución (milla extra) ----

    @Test
    void devolverReservaActiva_MarcaDevuelta_Y_LibrosDisponibles() {
        Reserva reserva = new Reserva();
        reserva.setId(10L);
        reserva.setEstado(Reserva.Estado.ACTIVA);
        reserva.setFechaReserva(LocalDate.of(2026, 12, 28));
        reserva.setCliente(cliente);

        DetalleReserva d1 = new DetalleReserva();
        d1.setLibro(libro1); // disponible=false (simulado como reservado)
        libro1.setDisponible(false);
        reserva.addDetalle(d1);

        when(reservaRepository.findById(10L)).thenReturn(Optional.of(reserva));
        when(reservaRepository.save(any(Reserva.class))).thenAnswer(inv -> inv.getArgument(0));
        when(libroRepository.save(any(Libro.class))).thenAnswer(inv -> inv.getArgument(0));

        ReservaResponse response = reservaService.devolver(10L);

        assertEquals(Reserva.Estado.DEVUELTA.name(), response.estado());
        assertNotNull(response.fechaDevolucion());
        assertEquals(LocalDate.now(), response.fechaDevolucion());
        assertTrue(libro1.isDisponible()); // libro vuelve a disponible

        // Verificó que se guardó la reserva con estado DEVUELTA
        ArgumentCaptor<Reserva> captor = ArgumentCaptor.forClass(Reserva.class);
        verify(reservaRepository).save(captor.capture());
        assertEquals(Reserva.Estado.DEVUELTA, captor.getValue().getEstado());
    }

    @Test
    void devolverReservaInexistente_Lanza404() {
        when(reservaRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> reservaService.devolver(99L));
    }

    @Test
    void devolverReservaYaDevuelta_Lanza409() {
        Reserva reserva = new Reserva();
        reserva.setId(10L);
        reserva.setEstado(Reserva.Estado.DEVUELTA);

        when(reservaRepository.findById(10L)).thenReturn(Optional.of(reserva));

        BusinessException ex = assertThrows(BusinessException.class, () -> reservaService.devolver(10L));

        assertTrue(ex.getMessage().contains("ya fue devuelta"));
        verify(reservaRepository, never()).save(any());
    }
}
