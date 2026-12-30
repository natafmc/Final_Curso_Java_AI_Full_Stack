package com.mitocode.biblioteca.service;

import com.mitocode.biblioteca.dto.ReservaRequest;
import com.mitocode.biblioteca.dto.ReservaResponse;
import com.mitocode.biblioteca.entity.Cliente;
import com.mitocode.biblioteca.entity.DetalleReserva;
import com.mitocode.biblioteca.entity.Libro;
import com.mitocode.biblioteca.entity.Reserva;
import com.mitocode.biblioteca.exception.BusinessException;
import com.mitocode.biblioteca.exception.ResourceNotFoundException;
import com.mitocode.biblioteca.repository.ClienteRepository;
import com.mitocode.biblioteca.repository.LibroRepository;
import com.mitocode.biblioteca.repository.ReservaRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class ReservaService {

    private final ReservaRepository reservaRepository;
    private final ClienteRepository clienteRepository;
    private final LibroRepository libroRepository;

    public ReservaService(ReservaRepository reservaRepository,
                          ClienteRepository clienteRepository,
                          LibroRepository libroRepository) {
        this.reservaRepository = reservaRepository;
        this.clienteRepository = clienteRepository;
        this.libroRepository = libroRepository;
    }

    /**
     * Registra una reserva con uno o más libros en una única transacción:
     * crea la reserva, sus detalles y marca los libros como no disponibles.
     * Ante cualquier error, todo se revierte (rollback).
     */
    @Transactional
    public ReservaResponse registrar(ReservaRequest request) {
        Cliente cliente = clienteRepository.findById(request.cliente().id())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Cliente no encontrado: id=" + request.cliente().id()));

        Reserva reserva = new Reserva();
        reserva.setFechaReserva(LocalDate.now());
        reserva.setCliente(cliente);

        for (ReservaRequest.DetalleReservaRef detalleRef : request.detalles()) {
            Long libroId = detalleRef.libro().id();
            Libro libro = libroRepository.findByIdParaReserva(libroId)
                    .orElseThrow(() -> new ResourceNotFoundException("Libro no encontrado: id=" + libroId));
            if (!libro.isDisponible()) {
                throw new BusinessException("Libro no disponible: id=" + libroId);
            }
            libro.setDisponible(false);

            DetalleReserva detalle = new DetalleReserva();
            detalle.setLibro(libro);
            reserva.addDetalle(detalle);
        }

        return toResponse(reservaRepository.save(reserva));
    }

    /** Lista todas las reservas (fecha, cliente y libros reservados), más recientes primero. */
    @Transactional(readOnly = true)
    public List<ReservaResponse> listar() {
        return reservaRepository.findAll(Sort.by(Sort.Direction.DESC, "fechaReserva"))
                .stream().map(this::toResponse).toList();
    }

    /** Consulta las reservas de un cliente. */
    @Transactional(readOnly = true)
    public List<ReservaResponse> listarPorCliente(Long clienteId) {
        if (!clienteRepository.existsById(clienteId)) {
            throw new ResourceNotFoundException("Cliente no encontrado: id=" + clienteId);
        }
        return reservaRepository.findByClienteIdOrderByFechaReservaDesc(clienteId)
                .stream().map(this::toResponse).toList();
    }

    /**
     * Devuelve los libros de una reserva activa: marca la reserva como DEVUELTA,
     * registra la fecha de devolución y vuelve a poner disponible cada libro del detalle.
     * Todo en una única transacción.
     */
    @Transactional
    public ReservaResponse devolver(Long reservaId) {
        Reserva reserva = reservaRepository.findById(reservaId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Reserva no encontrada: id=" + reservaId));

        if (reserva.getEstado() == Reserva.Estado.DEVUELTA) {
            throw new BusinessException("La reserva ya fue devuelta: id=" + reservaId);
        }

        reserva.setEstado(Reserva.Estado.DEVUELTA);
        reserva.setFechaDevolucion(LocalDate.now());

        for (DetalleReserva detalle : reserva.getDetalles()) {
            Libro libro = detalle.getLibro();
            libro.setDisponible(true);
            libroRepository.save(libro);
        }

        return toResponse(reservaRepository.save(reserva));
    }

    private ReservaResponse toResponse(Reserva reserva) {
        Cliente c = reserva.getCliente();
        List<ReservaResponse.DetalleReservaResponse> detalles = reserva.getDetalles().stream()
                .map(d -> new ReservaResponse.DetalleReservaResponse(
                        d.getId(),
                        new ReservaResponse.LibroResumen(
                                d.getLibro().getId(), d.getLibro().getTitulo(), d.getLibro().getAutor(),
                                d.getLibro().getIsbn(), d.getLibro().isDisponible())))
                .toList();

        return new ReservaResponse(
                reserva.getId(),
                reserva.getFechaReserva(),
                reserva.getFechaDevolucion(),
                reserva.getEstado() != null ? reserva.getEstado().name() : "ACTIVA",
                new ReservaResponse.ClienteResumen(c.getId(), c.getNombres(), c.getApellidos(),
                        c.getCedula(), c.getEmail()),
                detalles);
    }
}
