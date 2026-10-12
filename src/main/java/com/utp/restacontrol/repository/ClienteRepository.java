package com.utp.restacontrol.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.utp.restacontrol.model.Cliente;

@Repository
public interface ClienteRepository
        extends JpaRepository<Cliente, UUID> {

    Optional<Cliente> findByCodigoIgnoreCase(String codigo);

}
