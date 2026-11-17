package com.utp.restacontrol.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.utp.restacontrol.model.Comprobante;

@Repository
public interface ComprobanteRepository
        extends JpaRepository<Comprobante, UUID> {

    List<Comprobante> findByIdAtencion(UUID idAtencion);

    boolean existsByIdAtencionAndEstadoNotIgnoreCase(
            UUID idAtencion,
            String estado
    );
}