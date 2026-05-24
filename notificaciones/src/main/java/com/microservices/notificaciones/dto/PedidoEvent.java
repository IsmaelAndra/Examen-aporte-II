package com.microservices.notificaciones.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class PedidoEvent {

    private Long pedidoId;
    private Long clienteId;
    private Long productoId;
    private Integer cantidad;
    private String estado;
}
