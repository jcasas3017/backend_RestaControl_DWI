package com.utp.restacontrol.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.utp.restacontrol.dto.MesaRequest;
import com.utp.restacontrol.dto.MesaResponse;
import com.utp.restacontrol.exception.RecursoNoEncontradoException;

@Service
public class MesaService {

    private final List<MesaResponse> mesas = new ArrayList<>();

    public MesaService() {

        mesas.add(
            new MesaResponse(
                UUID.randomUUID(),
                "M001",
                4,
                "Primer piso",
                true,
                "DISPONIBLE",
                LocalDate.now(),
                LocalDate.now()
            )
        );

        mesas.add(
            new MesaResponse(
                UUID.randomUUID(),
                "M002",
                6,
                "Segundo piso",
                true,
                "DISPONIBLE",
                LocalDate.now(),
                LocalDate.now()
            )
        );
    }

    public List<MesaResponse> listarMesas() {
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
                .filter(mesa ->
                    mesa.codigo().equalsIgnoreCase(codigo)
                )
                .findFirst()
                .orElseThrow(() ->
                    new RecursoNoEncontradoException(
                        "Mesa no encontrada con código: " + codigo
                    )
                );
    }

    public MesaResponse registrarMesa(
            MesaRequest request) {

        MesaResponse mesa =
                new MesaResponse(
                    UUID.randomUUID(),
                    request.codigo(),
                    request.capacidad(),
                    request.ubicacion(),
                    request.activa(),
                    request.estado(),
                    request.fecha_creacion(),
                    request.fecha_actualizacion()
                );

        mesas.add(mesa);

        return mesa;
    }

    public MesaResponse actualizarMesa(
            UUID id,
            MesaRequest request) {

        MesaResponse actual =
                buscarMesaPorId(id);

        int posicion =
                mesas.indexOf(actual);

        MesaResponse actualizada =
                new MesaResponse(
                    id,
                    request.codigo(),
                    request.capacidad(),
                    request.ubicacion(),
                    request.activa(),
                    request.estado(),
                    request.fecha_creacion(),
                    request.fecha_actualizacion()
                );

        mesas.set(
            posicion,
            actualizada
        );

        return actualizada;
    }
}