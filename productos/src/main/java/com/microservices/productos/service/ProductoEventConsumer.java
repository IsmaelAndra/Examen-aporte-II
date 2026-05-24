package com.microservices.productos.service;

import com.microservices.productos.dto.PedidoEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductoEventConsumer {

    private final ProductoService productoService;

    @KafkaListener(topics = "pedidos-topic", groupId = "productos-group")
    public void consumirEventoPedido(PedidoEvent evento) {
        log.info("Evento de pedido recibido: {}", evento);
        try {
            productoService.descontarStock(evento.getProductoId(), evento.getCantidad());
            log.info("Stock actualizado correctamente para el producto ID: {}", evento.getProductoId());
        } catch (Exception e) {
            log.error("Error al procesar evento de pedido: {}", e.getMessage(), e);
        }
    }
}
