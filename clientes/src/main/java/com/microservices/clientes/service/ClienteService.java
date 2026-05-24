package com.microservices.clientes.service;

import com.microservices.clientes.dto.ClienteRequest;
import com.microservices.clientes.dto.ClienteResponse;
import com.microservices.clientes.entity.Cliente;
import com.microservices.clientes.exception.ResourceNotFoundException;
import com.microservices.clientes.repository.ClienteRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ClienteService {

    private final ClienteRepository clienteRepository;

    @Transactional
    public ClienteResponse crearCliente(ClienteRequest request) {
        log.info("Creando cliente: {}", request.getCorreo());
        Cliente cliente = Cliente.builder()
                .nombre(request.getNombre())
                .correo(request.getCorreo())
                .build();
        cliente = clienteRepository.save(cliente);
        log.info("Cliente creado con ID: {}", cliente.getId());
        return ClienteResponse.fromEntity(cliente);
    }

    @Transactional(readOnly = true)
    public List<ClienteResponse> listarClientes() {
        log.info("Listando todos los clientes");
        return clienteRepository.findAll().stream()
                .map(ClienteResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public ClienteResponse buscarCliente(Long id) {
        log.info("Buscando cliente por ID: {}", id);
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente no encontrado con ID: " + id));
        return ClienteResponse.fromEntity(cliente);
    }

    @Transactional
    public void eliminarCliente(Long id) {
        log.info("Eliminando cliente con ID: {}", id);
        if (!clienteRepository.existsById(id)) {
            throw new ResourceNotFoundException("Cliente no encontrado con ID: " + id);
        }
        clienteRepository.deleteById(id);
        log.info("Cliente eliminado con ID: {}", id);
    }
}
