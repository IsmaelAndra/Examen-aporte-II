package com.microservices.productos.service;

import com.microservices.productos.dto.ProductoRequest;
import com.microservices.productos.dto.ProductoResponse;
import com.microservices.productos.entity.Producto;
import com.microservices.productos.exception.ResourceNotFoundException;
import com.microservices.productos.repository.ProductoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductoService {

    private final ProductoRepository productoRepository;

    @Transactional
    public ProductoResponse crearProducto(ProductoRequest request) {
        log.info("Creando producto: {}", request.getNombre());
        Producto producto = Producto.builder()
                .nombre(request.getNombre())
                .precio(request.getPrecio())
                .stock(request.getStock())
                .build();
        producto = productoRepository.save(producto);
        log.info("Producto creado con ID: {}", producto.getId());
        return ProductoResponse.fromEntity(producto);
    }

    @Transactional(readOnly = true)
    public List<ProductoResponse> listarProductos() {
        log.info("Listando todos los productos");
        return productoRepository.findAll().stream()
                .map(ProductoResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public ProductoResponse buscarProducto(Long id) {
        log.info("Buscando producto por ID: {}", id);
        Producto producto = productoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado con ID: " + id));
        return ProductoResponse.fromEntity(producto);
    }

    @Transactional
    public ProductoResponse actualizarProducto(Long id, ProductoRequest request) {
        log.info("Actualizando producto con ID: {}", id);
        Producto producto = productoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado con ID: " + id));
        producto.setNombre(request.getNombre());
        producto.setPrecio(request.getPrecio());
        producto.setStock(request.getStock());
        producto = productoRepository.save(producto);
        log.info("Producto actualizado con ID: {}", id);
        return ProductoResponse.fromEntity(producto);
    }

    @Transactional
    public void descontarStock(Long productoId, Integer cantidad) {
        log.info("Descontando {} unidades del producto ID: {}", cantidad, productoId);
        Producto producto = productoRepository.findById(productoId)
                .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado con ID: " + productoId));
        if (producto.getStock() < cantidad) {
            throw new IllegalStateException("Stock insuficiente para el producto ID: " + productoId
                    + ". Stock actual: " + producto.getStock() + ", requerido: " + cantidad);
        }
        producto.setStock(producto.getStock() - cantidad);
        productoRepository.save(producto);
        log.info("Stock actualizado. Nuevo stock del producto ID {}: {}", productoId, producto.getStock());
    }
}
