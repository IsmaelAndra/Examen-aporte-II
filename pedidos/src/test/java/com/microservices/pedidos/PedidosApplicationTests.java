package com.microservices.pedidos;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

class PedidosApplicationTests {

    @Test
    void contextLoads() {
        assertDoesNotThrow(() -> Class.forName("com.microservices.pedidos.PedidosApplication"));
    }
}
