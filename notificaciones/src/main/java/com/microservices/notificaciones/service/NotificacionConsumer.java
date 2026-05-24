package com.microservices.notificaciones.service;

import com.microservices.notificaciones.dto.PedidoEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class NotificacionConsumer {

    @KafkaListener(topics = "pedidos-topic", groupId = "notificaciones-group")
    public void consumirEventoPedido(PedidoEvent evento) {
        log.info("========================================");
        log.info("NOTIFICACIÓN: Pedido recibido correctamente");
        log.info("ID Pedido: {}", evento.getPedidoId());
        log.info("Cliente ID: {}", evento.getClienteId());
        log.info("Producto ID: {}", evento.getProductoId());
        log.info("Cantidad: {}", evento.getCantidad());
        log.info("Estado: {}", evento.getEstado());
        log.info("========================================");
    }
}
