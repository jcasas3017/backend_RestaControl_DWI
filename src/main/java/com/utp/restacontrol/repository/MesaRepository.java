
package com.utp.restacontrol.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.utp.restacontrol.model.Mesa;
import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

@Repository
public interface MesaRepository
        extends JpaRepository<Mesa, UUID> {

    Optional<Mesa> findByCodigoIgnoreCase(String codigo);

    boolean existsByCodigoIgnoreCase(String codigo);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT m FROM Mesa m WHERE m.id = :id")
    Optional<Mesa> buscarPorIdParaOcupar(@Param("id") UUID id);

    @Query("""
        SELECT COUNT(a)
        FROM Atencion a
        WHERE a.idMesa = :idMesa
        AND LOWER(TRIM(a.estado)) = 'abierta'
        AND a.cierreEn IS NULL
        """)
    long contarAtencionesAbiertas(
            @Param("idMesa") UUID idMesa
    );
}
