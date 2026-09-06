package com.utp.restacontrol.service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.utp.restacontrol.dto.MesaRequest;
import com.utp.restacontrol.dto.MesaResponse;
import com.utp.restacontrol.exception.RecursoNoEncontradoException;

public class MesaService {
    private final List<MesaResponse> mesas = new ArrayList<>();

    public MesaService() {

        mesas.add(
            new MesaResponse(
                UUID.randomUUID(),
                "M001",
                "Mesa 01",
                1,
                true
            )
        );

        mesas.add(
            new MesaResponse(
                UUID.randomUUID(),
                "M002",
                "Mesa 02",
                2,
                true
            )
        );
    }

    public List<MesaResponse> listarMesa() {
        return mesas;
    }

    public MesaResponse buscarMesaPorId(UUID id) {

        return mesas.stream()
                .filter(mesa -> mesa.id().equals(id))
                .findFirst()
                .orElseThrow(() ->
                    new RecursoNoEncontradoException(
                        "Mesa no encontrada"
                    )
                );
    }
    public MesaResponse buscarPorCodigo(String codigo) {
        return mesas.stream()
                .filter(mesa -> mesa.codigo().equalsIgnoreCase(codigo))
                .findFirst()
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "Mesa no encontrada con código: " + codigo
                ));
    }

    public MesaResponse registrarMesa(
            MesaRequest request) {

        MesaResponse mesa =
                new MesaResponse(
                    UUID.randomUUID(),
                    request.codigo(),
                    request.nombre(),
                    request.precio(),
                    request.disponible(),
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
                    request.capacidad(),
                    request.ubicacion(),
                    request.activa(),
                    request.estado(),
                    request.fecha_creacion(),
                    request.fecha_actualizacion()
                );

        categorias.set(posicion, actualizada);

        return actualizada;
    }

}
