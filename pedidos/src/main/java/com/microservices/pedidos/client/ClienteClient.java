package com.microservices.pedidos.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "clientes-service")
public interface ClienteClient {

    @GetMapping("/api/clientes/{id}")
    void buscarCliente(@PathVariable("id") Long id);
}
