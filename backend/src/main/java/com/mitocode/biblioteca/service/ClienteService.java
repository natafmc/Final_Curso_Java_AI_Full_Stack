package com.mitocode.biblioteca.service;

import com.mitocode.biblioteca.dto.ClienteRequest;
import com.mitocode.biblioteca.dto.ClienteResponse;
import com.mitocode.biblioteca.entity.Cliente;
import com.mitocode.biblioteca.exception.ResourceNotFoundException;
import com.mitocode.biblioteca.repository.ClienteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ClienteService {

    private final ClienteRepository clienteRepository;

    public ClienteService(ClienteRepository clienteRepository) {
        this.clienteRepository = clienteRepository;
    }

    @Transactional(readOnly = true)
    public List<ClienteResponse> listar() {
        return clienteRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public ClienteResponse obtener(Long id) {
        return toResponse(buscar(id));
    }

    @Transactional
    public ClienteResponse crear(ClienteRequest request) {
        Cliente cliente = new Cliente();
        aplicar(cliente, request);
        return toResponse(clienteRepository.save(cliente));
    }

    @Transactional
    public ClienteResponse actualizar(Long id, ClienteRequest request) {
        Cliente cliente = buscar(id);
        aplicar(cliente, request);
        return toResponse(clienteRepository.save(cliente));
    }

    @Transactional
    public void eliminar(Long id) {
        Cliente cliente = buscar(id);
        clienteRepository.delete(cliente);
    }

    private Cliente buscar(Long id) {
        return clienteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente no encontrado: id=" + id));
    }

    private void aplicar(Cliente cliente, ClienteRequest request) {
        cliente.setNombres(request.nombres());
        cliente.setApellidos(request.apellidos());
        cliente.setCedula(request.cedula());
        cliente.setEmail(request.email());
    }

    private ClienteResponse toResponse(Cliente cliente) {
        return new ClienteResponse(cliente.getId(), cliente.getNombres(), cliente.getApellidos(),
                cliente.getCedula(), cliente.getEmail());
    }
}
