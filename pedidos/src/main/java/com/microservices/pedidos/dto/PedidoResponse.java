package com.microservices.pedidos.dto;

import com.microservices.pedidos.entity.Pedido;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PedidoResponse {

    private Long id;
    private Long clienteId;
    private Long productoId;
    private Integer cantidad;
    private LocalDateTime fecha;
    private String estado;

    public static PedidoResponse fromEntity(Pedido pedido) {
        return PedidoResponse.builder()
                .id(pedido.getId())
                .clienteId(pedido.getClienteId())
                .productoId(pedido.getProductoId())
                .cantidad(pedido.getCantidad())
                .fecha(pedido.getFecha())
                .estado(pedido.getEstado())
                .build();
    }
}
