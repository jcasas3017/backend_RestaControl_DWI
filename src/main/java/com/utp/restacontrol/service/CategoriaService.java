
package com.utp.restacontrol.service;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.utp.restacontrol.dto.CategoriaRequest;
import com.utp.restacontrol.dto.CategoriaResponse;
import com.utp.restacontrol.exception.RecursoNoEncontradoException;
import com.utp.restacontrol.model.Categoria;
import com.utp.restacontrol.repository.CategoriaRepository;
import jakarta.persistence.EntityManager;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;
    private final EntityManager entityManager;

    public CategoriaService(
            CategoriaRepository categoriaRepository,
            EntityManager entityManager) {

        this.categoriaRepository = categoriaRepository;
        this.entityManager = entityManager;
    }

    private CategoriaResponse convertirRespuesta(Categoria categoria) {
        return new CategoriaResponse(
                categoria.getId(),
                categoria.getCodigo(),
                categoria.getNombre(),
                categoria.getOrden(),
                categoria.getActivo()
        );
    }

    public List<CategoriaResponse> listarCategorias() {
        return categoriaRepository.findAll()
                .stream()
                .map(this::convertirRespuesta)
                .toList();
    }

    public CategoriaResponse buscarCategoriaPorId(UUID id) {
        Categoria categoria = categoriaRepository.findById(id)
                .orElseThrow(() ->
                        new RecursoNoEncontradoException(
                                "Categoría no encontrada"
                        )
                );

        return convertirRespuesta(categoria);
    }

    public CategoriaResponse buscarPorCodigo(String codigo) {
        Categoria categoria = categoriaRepository
                .findByCodigoIgnoreCase(codigo)
                .orElseThrow(() ->
                        new RecursoNoEncontradoException(
                                "Categoría no encontrada con código: " + codigo
                        )
                );

        return convertirRespuesta(categoria);
    }

    
    @Transactional
    public CategoriaResponse registrarCategoria(CategoriaRequest request) {

        Categoria categoria = new Categoria();

        categoria.setNombre(request.nombre());
        categoria.setOrden(request.orden());
        categoria.setActivo(request.activo());

        // Guardar en PostgreSQL y ejecutar el INSERT
        Categoria guardada = categoriaRepository.saveAndFlush(categoria);

        // Recuperar los valores generados por el trigger
        entityManager.refresh(guardada);

        return convertirRespuesta(guardada);
    }


    public CategoriaResponse actualizarCategoria(
            UUID id,
            CategoriaRequest request) {

        Categoria categoria = categoriaRepository.findById(id)
                .orElseThrow(() ->
                        new RecursoNoEncontradoException(
                                "Categoría no encontrada"
                        )
                );

        categoria.setNombre(request.nombre());
        categoria.setOrden(request.orden());
        categoria.setActivo(request.activo());

        Categoria actualizada = categoriaRepository.save(categoria);

        return convertirRespuesta(actualizada);
    }
}
