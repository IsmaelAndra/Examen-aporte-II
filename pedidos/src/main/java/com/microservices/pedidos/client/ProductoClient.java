package com.microservices.pedidos.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "productos-service")
public interface ProductoClient {

    @GetMapping("/api/productos/{id}")
    void buscarProducto(@PathVariable("id") Long id);
}
