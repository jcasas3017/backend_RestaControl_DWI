
package com.utp.restacontrol.service;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityManager;

import com.utp.restacontrol.dto.PlatoRequest;
import com.utp.restacontrol.dto.PlatoResponse;
import com.utp.restacontrol.exception.RecursoNoEncontradoException;
import com.utp.restacontrol.model.Plato;
import com.utp.restacontrol.repository.PlatoRepository;
import com.utp.restacontrol.repository.CategoriaRepository;

@Service
public class PlatoService {

    private final PlatoRepository platoRepository;
    private final CategoriaRepository categoriaRepository;
    private final EntityManager entityManager;

    public PlatoService(
            PlatoRepository platoRepository,
            CategoriaRepository categoriaRepository,
            EntityManager entityManager) {

        this.platoRepository = platoRepository;
        this.categoriaRepository = categoriaRepository;
        this.entityManager = entityManager;
    }

    private PlatoResponse convertirRespuesta(Plato plato) {

        return new PlatoResponse(
                plato.getId(),
                plato.getCodigo(),
                plato.getIdCategoria(),
                plato.getNombre(),
                plato.getDescripcion(),
                plato.getPrecio(),
                plato.getDisponible(),
                plato.getActivo()
        );
    }

    public List<PlatoResponse> listarPlatos() {

        return platoRepository.findAll()
                .stream()
                .map(this::convertirRespuesta)
                .toList();
    }

    public PlatoResponse buscarPlatoPorId(UUID id) {

        Plato plato = platoRepository.findById(id)
                .orElseThrow(() ->
                        new RecursoNoEncontradoException(
                                "Plato no encontrado"
                        )
                );

        return convertirRespuesta(plato);
    }

    public PlatoResponse buscarPorCodigo(String codigo) {

        Plato plato = platoRepository
                .findByCodigoIgnoreCase(codigo)
                .orElseThrow(() ->
                        new RecursoNoEncontradoException(
                                "Plato no encontrado con código: " + codigo
                        )
                );

        return convertirRespuesta(plato);
    }

    @Transactional
    public PlatoResponse registrarPlato(PlatoRequest request) {

        // Validar que la categoría exista
        if (request.idCategoria() == null ||
                !categoriaRepository.existsById(request.idCategoria())) {

            throw new RecursoNoEncontradoException(
                    "Categoría no encontrada"
            );
        }

        Plato plato = new Plato();

        plato.setIdCategoria(request.idCategoria());
        plato.setNombre(request.nombre());
        plato.setDescripcion(request.descripcion());
        plato.setPrecio(request.precio());
        plato.setDisponible(request.disponible() != null
                ? request.disponible() : true);
        plato.setActivo(request.activo() != null
                ? request.activo() : true);

        // PostgreSQL genera UUID y código automáticamente
        Plato guardado = platoRepository.saveAndFlush(plato);

        // Recuperar valores generados por PostgreSQL
        entityManager.refresh(guardado);

        return convertirRespuesta(guardado);
    }

    @Transactional
    public PlatoResponse actualizarPlato(
            UUID id,
            PlatoRequest request) {

        Plato plato = platoRepository.findById(id)
                .orElseThrow(() ->
                        new RecursoNoEncontradoException(
                                "Plato no encontrado"
                        )
                );

        // Validar la categoría
        if (request.idCategoria() == null ||
                !categoriaRepository.existsById(request.idCategoria())) {

            throw new RecursoNoEncontradoException(
                    "Categoría no encontrada"
            );
        }

        // El código no se modifica porque lo genera PostgreSQL
        plato.setIdCategoria(request.idCategoria());
        plato.setNombre(request.nombre());
        plato.setDescripcion(request.descripcion());
        plato.setPrecio(request.precio());
        plato.setDisponible(request.disponible());
        plato.setActivo(request.activo());

        Plato actualizado = platoRepository.saveAndFlush(plato);

        entityManager.refresh(actualizado);

        return convertirRespuesta(actualizado);
    }

    @Transactional
    public void eliminarPlato(UUID id) {

        Plato plato = platoRepository.findById(id)
                .orElseThrow(() ->
                        new RecursoNoEncontradoException(
                                "Plato no encontrado"
                        )
                );

        platoRepository.delete(plato);
    }

    @Transactional
    public PlatoResponse cambiarEstadoPlato(UUID id) {

        Plato plato = platoRepository.findById(id)
                .orElseThrow(() ->
                        new RecursoNoEncontradoException(
                                "Plato no encontrado"
                        )
                );

        // Cambiar el estado actual
        plato.setActivo(!Boolean.TRUE.equals(plato.getActivo()));

        Plato actualizado = platoRepository.save(plato);

        return convertirRespuesta(actualizado);
    }
}
