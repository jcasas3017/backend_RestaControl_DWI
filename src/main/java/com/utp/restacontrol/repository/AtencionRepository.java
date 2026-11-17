package com.utp.restacontrol.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.utp.restacontrol.model.Atencion;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AtencionRepository extends JpaRepository<Atencion, UUID> {

    // Consultar ocupación según fecha y hora.
    @Query("""
        SELECT a
        FROM Atencion a
        WHERE a.aperturaEn <= :fechaHora
          AND (
              a.cierreEn IS NULL
              OR a.cierreEn > :fechaHora
          )
          AND LOWER(TRIM(a.estado)) <> 'anulada'
        """)
    List<Atencion> buscarAtencionesEnFechaHora(
            @Param("fechaHora") LocalDateTime fechaHora
    );

    // Validar si una mesa ya tiene una atención abierta.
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

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT a FROM Atencion a WHERE a.id = :id")
    Optional<Atencion> buscarPorIdParaCobrar(
            @Param("id") UUID id
    );
    @Query("""
        SELECT a
        FROM Atencion a
        WHERE LOWER(TRIM(a.estado)) = 'abierta'
        AND a.cierreEn IS NULL
        """)
    List<Atencion> buscarAtencionesAbiertas();
}