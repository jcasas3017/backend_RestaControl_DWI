package com.utp.restacontrol.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.DeleteMapping;

import com.utp.restacontrol.dto.ProductoRequest;
import com.utp.restacontrol.dto.ProductoResponse;
import com.utp.restacontrol.service.ProductoService;

@RestController
@RequestMapping("/api/productos")
public class ProductoController {

    @Autowired
    private ProductoService productoService;

    @GetMapping
    public List<ProductoResponse> listarProductos() {
        return productoService.listarProductos();
    }

    @GetMapping("/{id}")
    public ProductoResponse buscarProductoPorId(
            @PathVariable UUID id) {

        return productoService.buscarProductoPorId(id);
    }

    @GetMapping("/codigo/{codigo}")
    public ProductoResponse buscarProductoPorCodigo(
            @PathVariable String codigo) {

        return productoService.buscarPorCodigo(codigo);
    }

    @PostMapping
    public ResponseEntity<ProductoResponse> registrarProducto(
            @RequestBody ProductoRequest request) {

        ProductoResponse producto =
                productoService.registrarProducto(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(producto);
    }

    @PutMapping("/{id}")
    public ProductoResponse actualizarProducto(
            @PathVariable UUID id,
            @RequestBody ProductoRequest request) {

        return productoService.actualizarProducto(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarProducto(
            @PathVariable UUID id) {

        productoService.eliminarProducto(id);

        return ResponseEntity.noContent().build();
    }
}
