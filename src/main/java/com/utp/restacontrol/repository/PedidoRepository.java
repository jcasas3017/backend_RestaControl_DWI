package com.utp.restacontrol.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.utp.restacontrol.model.Pedido;

@Repository
public interface PedidoRepository
        extends JpaRepository<Pedido, UUID> {

    List<Pedido> findByIdAtencionOrderByCreadoEnDesc(UUID idAtencion);
}