
package com.utp.restacontrol.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.utp.restacontrol.model.Plato;

@Repository
public interface PlatoRepository
        extends JpaRepository<Plato, UUID> {

    Optional<Plato> findByCodigoIgnoreCase(String codigo);
}
