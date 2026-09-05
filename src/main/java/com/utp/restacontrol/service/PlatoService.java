package com.utp.restacontrol.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.utp.restacontrol.dto.PlatoRequest;
import com.utp.restacontrol.dto.PlatoResponse;
import com.utp.restacontrol.exception.RecursoNoEncontradoException;

@Service
public class PlatoService {

    private final List<PlatoResponse> platos = new ArrayList<>();

    public PlatoService() {

        UUID categoriaPlatosFondo = UUID.randomUUID();

        platos.add(
            new PlatoResponse(
                UUID.randomUUID(),
                "PLA001",
                categoriaPlatosFondo,
                "Lomo Saltado",
                "Lomo con papas y arroz",
                new BigDecimal("28.90"),
                true,
                true
            )
        );

        platos.add(
            new PlatoResponse(
                UUID.randomUUID(),
                "PLA002",
                categoriaPlatosFondo,
                "Arroz con Pollo",
                "Arroz acompañado de pollo",
                new BigDecimal("22.50"),
                true,
                true
            )
        );
    }

    public List<PlatoResponse> listarPlatos() {
        return platos;
    }

    public PlatoResponse buscarPlatoPorId(UUID id) {
        return platos.stream()
                .filter(plato -> plato.id().equals(id))
                .findFirst()
                .orElseThrow(() ->
                    new RecursoNoEncontradoException(
                        "Plato no encontrado"
                    )
                );
    }

    public PlatoResponse buscarPorCodigo(String codigo) {
        return platos.stream()
                .filter(plato -> plato.codigo().equalsIgnoreCase(codigo))
                .findFirst()
                .orElseThrow(() ->
                    new RecursoNoEncontradoException(
                        "Plato no encontrado con código: " + codigo
                    )
                );
    }

    public PlatoResponse registrarPlato(PlatoRequest request) {

        PlatoResponse plato = new PlatoResponse(
                UUID.randomUUID(),
                request.codigo(),
                request.idCategoria(),
                request.nombre(),
                request.descripcion(),
                request.precio(),
                request.disponible(),
                request.activo()
        );

        platos.add(plato);

        return plato;
    }

    public PlatoResponse actualizarPlato(
            UUID id,
            PlatoRequest request) {

        PlatoResponse actual = buscarPlatoPorId(id);

        int posicion = platos.indexOf(actual);

        PlatoResponse actualizado = new PlatoResponse(
                id,
                request.codigo(),
                request.idCategoria(),
                request.nombre(),
                request.descripcion(),
                request.precio(),
                request.disponible(),
                request.activo()
        );

        platos.set(posicion, actualizado);

        return actualizado;
    }
    
    public void eliminarPlato(UUID id) {

        PlatoResponse plato = buscarPlatoPorId(id);

        platos.remove(plato);
    }
}