package com.utp.restacontrol.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.utp.restacontrol.model.DetallePedido;

@Repository
public interface DetallePedidoRepository
        extends JpaRepository<DetallePedido, UUID> {

    List<DetallePedido> findByIdPedido(UUID idPedido);
}
