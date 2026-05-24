package com.microservices.pedidos.service;

import com.microservices.pedidos.dto.PedidoEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class PedidoEventPublisher {

    private static final String TOPIC = "pedidos-topic";
    private final KafkaTemplate<String, PedidoEvent> kafkaTemplate;

    public void publicarEvento(PedidoEvent evento) {
        log.info("Publicando evento de pedido: {}", evento);
        kafkaTemplate.send(TOPIC, String.valueOf(evento.getPedidoId()), evento)
                .whenComplete((result, ex) -> {
                    if (ex == null) {
                        log.info("Evento publicado exitosamente en topic {} - offset: {}",
                                TOPIC, result.getRecordMetadata().offset());
                    } else {
                        log.error("Error al publicar evento en topic {}: {}", TOPIC, ex.getMessage(), ex);
                    }
                });
    }
}
