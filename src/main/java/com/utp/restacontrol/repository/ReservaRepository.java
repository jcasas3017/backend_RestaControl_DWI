package com.utp.restacontrol.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.utp.restacontrol.model.Reserva;

public interface ReservaRepository extends JpaRepository<Reserva, UUID> {

    @Query("""
        SELECT r
        FROM Reserva r
        WHERE r.idMesa IS NOT NULL
          AND r.fechaHora <= :fechaHora
          AND r.fechaHora > :inicioVentana
          AND LOWER(TRIM(r.estado)) IN ('pendiente', 'confirmada')
        """)
    List<Reserva> buscarReservasEnFechaHora(
            @Param("fechaHora") LocalDateTime fechaHora,
            @Param("inicioVentana") LocalDateTime inicioVentana
    );

    @Query("""
        SELECT COUNT(r)
        FROM Reserva r
        WHERE r.idMesa = :idMesa
        AND r.fechaHora <= :fechaHora
        AND r.fechaHora > :inicioVentana
        AND LOWER(TRIM(r.estado)) IN ('pendiente', 'confirmada')
        """)
    long contarReservasVigentes(
            @Param("idMesa") UUID idMesa,
            @Param("fechaHora") LocalDateTime fechaHora,
            @Param("inicioVentana") LocalDateTime inicioVentana
    );
}