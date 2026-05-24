package com.microservices.pedidos.service;

import com.microservices.pedidos.client.ClienteClient;
import com.microservices.pedidos.client.ProductoClient;
import com.microservices.pedidos.dto.PedidoEvent;
import com.microservices.pedidos.dto.PedidoRequest;
import com.microservices.pedidos.dto.PedidoResponse;
import com.microservices.pedidos.entity.Pedido;
import com.microservices.pedidos.exception.ResourceNotFoundException;
import com.microservices.pedidos.repository.PedidoRepository;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final PedidoEventPublisher eventPublisher;
    private final ClienteClient clienteClient;
    private final ProductoClient productoClient;

    @Transactional
    public PedidoResponse registrarPedido(PedidoRequest request) {
        log.info("Registrando pedido - clienteId: {}, productoId: {}, cantidad: {}",
                request.getClienteId(), request.getProductoId(), request.getCantidad());

        validarCliente(request.getClienteId());
        validarProducto(request.getProductoId());

        Pedido pedido = Pedido.builder()
                .clienteId(request.getClienteId())
                .productoId(request.getProductoId())
                .cantidad(request.getCantidad())
                .estado("CREADO")
                .build();
        pedido = pedidoRepository.save(pedido);
        log.info("Pedido registrado con ID: {}", pedido.getId());

        PedidoEvent evento = PedidoEvent.builder()
                .pedidoId(pedido.getId())
                .clienteId(pedido.getClienteId())
                .productoId(pedido.getProductoId())
                .cantidad(pedido.getCantidad())
                .estado(pedido.getEstado())
                .build();
        eventPublisher.publicarEvento(evento);

        return PedidoResponse.fromEntity(pedido);
    }

    @Transactional(readOnly = true)
    public List<PedidoResponse> listarPedidos() {
        log.info("Listando todos los pedidos");
        return pedidoRepository.findAll().stream()
                .map(PedidoResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public PedidoResponse buscarPedido(Long id) {
        log.info("Buscando pedido por ID: {}", id);
        Pedido pedido = pedidoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pedido no encontrado con ID: " + id));
        return PedidoResponse.fromEntity(pedido);
    }

    private void validarCliente(Long clienteId) {
        try {
            clienteClient.buscarCliente(clienteId);
            log.info("Cliente ID {} validado exitosamente", clienteId);
        } catch (FeignException.NotFound e) {
            log.warn("Cliente no encontrado con ID: {}", clienteId);
            throw new ResourceNotFoundException("Cliente no encontrado con ID: " + clienteId);
        } catch (FeignException e) {
            log.error("Error al validar cliente ID {}: {}", clienteId, e.getMessage());
            throw new RuntimeException("Error al validar cliente: " + e.getMessage());
        }
    }

    private void validarProducto(Long productoId) {
        try {
            productoClient.buscarProducto(productoId);
            log.info("Producto ID {} validado exitosamente", productoId);
        } catch (FeignException.NotFound e) {
            log.warn("Producto no encontrado con ID: {}", productoId);
            throw new ResourceNotFoundException("Producto no encontrado con ID: " + productoId);
        } catch (FeignException e) {
            log.error("Error al validar producto ID {}: {}", productoId, e.getMessage());
            throw new RuntimeException("Error al validar producto: " + e.getMessage());
        }
    }
}
