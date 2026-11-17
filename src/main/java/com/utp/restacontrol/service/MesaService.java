
package com.utp.restacontrol.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.utp.restacontrol.dto.MesaRequest;
import com.utp.restacontrol.dto.MesaResponse;
import com.utp.restacontrol.exception.RecursoNoEncontradoException;
import com.utp.restacontrol.model.Mesa;
import com.utp.restacontrol.repository.MesaRepository;

@Service
public class MesaService {

    private final MesaRepository mesaRepository;

    public MesaService(MesaRepository mesaRepository) {
        this.mesaRepository = mesaRepository;
    }

    @Transactional(readOnly = true)
    public List<MesaResponse> listarMesas() {
        return mesaRepository.findAll()
                .stream()
                .map(this::convertirRespuesta)
                .toList();
    }

    @Transactional(readOnly = true)
    public MesaResponse buscarMesaPorId(UUID id) {
        return convertirRespuesta(obtenerMesa(id));
    }

    @Transactional(readOnly = true)
    public MesaResponse buscarPorCodigo(String codigo) {
        Mesa mesa = mesaRepository.findByCodigoIgnoreCase(codigo)
                .orElseThrow(() ->
                        new RecursoNoEncontradoException(
                                "Mesa no encontrada con código: " + codigo
                        )
                );

        return convertirRespuesta(mesa);
    }

    @Transactional
    public MesaResponse registrarMesa(MesaRequest request) {

        validarMesa(request);

        String codigo = request.codigo().trim();

        if (mesaRepository.existsByCodigoIgnoreCase(codigo)) {
            throw new IllegalArgumentException(
                    "Ya existe una mesa con el código: " + codigo
            );
        }

        Mesa mesa = new Mesa();

        mesa.setCodigo(codigo);
        mesa.setCapacidad(request.capacidad());
        mesa.setUbicacion(request.ubicacion());
        mesa.setActiva(
                request.activa() != null ? request.activa() : true
        );
        mesa.setEstado(
                request.estado() != null
                        && !request.estado().isBlank()
                        ? request.estado().trim()
                        : "Disponible"
        );

        Mesa guardada = mesaRepository.saveAndFlush(mesa);

        return convertirRespuesta(guardada);
    }

    @Transactional
    public MesaResponse actualizarMesa(UUID id, MesaRequest request) {

        validarMesa(request);

        Mesa mesa = obtenerMesa(id);

        String codigo = request.codigo().trim();

        mesaRepository.findByCodigoIgnoreCase(codigo)
                .filter(existente -> !existente.getId().equals(id))
                .ifPresent(existente -> {
                    throw new IllegalArgumentException(
                            "Ya existe una mesa con el código: " + codigo
                    );
                });

        mesa.setCodigo(codigo);
        mesa.setCapacidad(request.capacidad());
        mesa.setUbicacion(request.ubicacion());

        if (request.activa() != null) {
            mesa.setActiva(request.activa());
        }

        if (request.estado() != null
                && !request.estado().isBlank()) {
            mesa.setEstado(request.estado().trim());
        }

        mesa.setFechaActualizacion(LocalDateTime.now());

        Mesa actualizada = mesaRepository.saveAndFlush(mesa);

        return convertirRespuesta(actualizada);
    }

    @Transactional
    public MesaResponse cambiarEstadoMesa(UUID id) {

        Mesa mesa = obtenerMesa(id);

        mesa.setActiva(!Boolean.TRUE.equals(mesa.getActiva()));
        mesa.setFechaActualizacion(LocalDateTime.now());

        Mesa actualizada = mesaRepository.saveAndFlush(mesa);

        return convertirRespuesta(actualizada);
    }

    private Mesa obtenerMesa(UUID id) {
        return mesaRepository.findById(id)
                .orElseThrow(() ->
                        new RecursoNoEncontradoException(
                                "Mesa no encontrada"
                        )
                );
    }

    private void validarMesa(MesaRequest request) {

        if (request == null) {
            throw new IllegalArgumentException(
                    "Los datos de la mesa son obligatorios"
            );
        }

        if (request.codigo() == null
                || request.codigo().isBlank()) {
            throw new IllegalArgumentException(
                    "El código de la mesa es obligatorio"
            );
        }

        if (request.codigo().trim().length() > 20) {
            throw new IllegalArgumentException(
                    "El código no puede superar 20 caracteres"
            );
        }

        if (request.capacidad() == null
                || request.capacidad() <= 0) {
            throw new IllegalArgumentException(
                    "La capacidad debe ser mayor que cero"
            );
        }

        if (request.ubicacion() != null
                && request.ubicacion().length() > 100) {
            throw new IllegalArgumentException(
                    "La ubicación no puede superar 100 caracteres"
            );
        }

        if (request.estado() != null
                && request.estado().length() > 30) {
            throw new IllegalArgumentException(
                    "El estado no puede superar 30 caracteres"
            );
        }
    }

    private MesaResponse convertirRespuesta(Mesa mesa) {
        return new MesaResponse(
                mesa.getId(),
                mesa.getCodigo(),
                mesa.getCapacidad(),
                mesa.getUbicacion(),
                mesa.getActiva(),
                mesa.getEstado(),
                mesa.getFechaCreacion(),
                mesa.getFechaActualizacion()
        );
    }
}
