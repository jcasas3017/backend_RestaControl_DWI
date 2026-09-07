package com.utp.restacontrol.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.utp.restacontrol.dto.ProductoRequest;
import com.utp.restacontrol.dto.ProductoResponse;
import com.utp.restacontrol.exception.RecursoNoEncontradoException;

@Service
public class ProductoService {

    private final List<ProductoResponse> productos = new ArrayList<>();

    public ProductoService() {
        // Datos de prueba simulando la base de datos
        productos.add(
            new ProductoResponse(
                UUID.randomUUID(),
                "PROD001",
                "Inca Kola 500ml",
                "Gaseosa nacional 500ml",
                new BigDecimal("5.00"),
                50,
                20,
                "unidad",
                true
            )
        );

        productos.add(
            new ProductoResponse(
                UUID.randomUUID(),
                "PROD002",
                "Coca Cola 500 ml",
                "Gaseosa 500ml",
                new BigDecimal("5.50"),
                36,
                20,
                "unidad",
                true
            )
        );
    }

    public List<ProductoResponse> listarProductos() {
        return productos;
    }

    public ProductoResponse buscarProductoPorId(UUID id) {
        return productos.stream()
                .filter(producto -> producto.id().equals(id))
                .findFirst()
                .orElseThrow(() ->
                    new RecursoNoEncontradoException(
                        "Producto no encontrado"
                    )
                );
    }

    public ProductoResponse buscarPorCodigo(String codigo) {
        return productos.stream()
                .filter(producto -> producto.codigo().equalsIgnoreCase(codigo))
                .findFirst()
                .orElseThrow(() ->
                    new RecursoNoEncontradoException(
                        "Producto no encontrado con código: " + codigo
                    )
                );
    }

    public ProductoResponse registrarProducto(ProductoRequest request) {

        ProductoResponse producto = new ProductoResponse(
                UUID.randomUUID(),
                request.codigo(),
                request.nombre(),
                request.descripcion(),
                request.precio(),
                request.stock(),
                request.stockMinimo(),
                request.unidad(),
                request.activo()
        );

        productos.add(producto);

        return producto;
    }

    public ProductoResponse actualizarProducto(
            UUID id,
            ProductoRequest request) {

        ProductoResponse actual = buscarProductoPorId(id);

        int posicion = productos.indexOf(actual);

        ProductoResponse actualizado = new ProductoResponse(
                id,
                request.codigo(),
                request.nombre(),
                request.descripcion(),
                request.precio(),
                request.stock(),
                request.stockMinimo(),
                request.unidad(),
                request.activo()
        );

        productos.set(posicion, actualizado);

        return actualizado;
    }
    
    public void eliminarProducto(UUID id) {

        ProductoResponse producto = buscarProductoPorId(id);

        productos.remove(producto);
    }
}