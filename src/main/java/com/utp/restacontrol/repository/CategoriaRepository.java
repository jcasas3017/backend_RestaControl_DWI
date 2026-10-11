
package com.utp.restacontrol.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.utp.restacontrol.model.Categoria;

@Repository
public interface CategoriaRepository
        extends JpaRepository<Categoria, UUID> {

    Optional<Categoria> findByCodigoIgnoreCase(String codigo);
}
