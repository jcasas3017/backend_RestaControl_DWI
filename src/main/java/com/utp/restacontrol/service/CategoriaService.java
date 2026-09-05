package com.utp.restacontrol.service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.utp.restacontrol.dto.CategoriaRequest;
import com.utp.restacontrol.dto.CategoriaResponse;
import com.utp.restacontrol.exception.RecursoNoEncontradoException;

@Service
public class CategoriaService {

    private final List<CategoriaResponse> categorias = new ArrayList<>();

    public CategoriaService() {

        categorias.add(
            new CategoriaResponse(
                UUID.randomUUID(),
                "CAT001",
                "Entradas",
                1,
                true
            )
        );

        categorias.add(
            new CategoriaResponse(
                UUID.randomUUID(),
                "CAT002",
                "Platos de fondo",
                2,
                true
            )
        );
    }

    public List<CategoriaResponse> listarCategorias() {
        return categorias;
    }

    public CategoriaResponse buscarCategoriaPorId(UUID id) {

        return categorias.stream()
                .filter(categoria -> categoria.id().equals(id))
                .findFirst()
                .orElseThrow(() ->
                    new RecursoNoEncontradoException(
                        "Categoría no encontrada"
                    )
                );
    }
    public CategoriaResponse buscarPorCodigo(String codigo) {
        return categorias.stream()
                .filter(categoria -> categoria.codigo().equalsIgnoreCase(codigo))
                .findFirst()
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "Categoría no encontrada con código: " + codigo
                ));
    }

    public CategoriaResponse registrarCategoria(
            CategoriaRequest request) {

        CategoriaResponse categoria =
                new CategoriaResponse(
                    UUID.randomUUID(),
                    request.codigo(),
                    request.nombre(),
                    request.orden(),
                    request.activo()
                );

        categorias.add(categoria);

        return categoria;
    }

    public CategoriaResponse actualizarCategoria(
            UUID id,
            CategoriaRequest request) {

        CategoriaResponse actual =
                buscarCategoriaPorId(id);

        int posicion = categorias.indexOf(actual);

        CategoriaResponse actualizada =
                new CategoriaResponse(
                    id,
                    request.codigo(),
                    request.nombre(),
                    request.orden(),
                    request.activo()
                );

        categorias.set(posicion, actualizada);

        return actualizada;
    }
}