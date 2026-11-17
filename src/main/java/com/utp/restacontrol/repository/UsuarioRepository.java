
package com.utp.restacontrol.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.utp.restacontrol.model.Usuario;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, UUID> {

    Optional<Usuario> findByUsername(String username);

    Optional<Usuario> findByCodigoIgnoreCase(String codigo);

    boolean existsByUsernameIgnoreCase(String username);

    boolean existsByCodigoIgnoreCase(String codigo);

    boolean existsByUsernameIgnoreCaseAndIdNot(
            String username,
            UUID id
    );

    boolean existsByCodigoIgnoreCaseAndIdNot(
            String codigo,
            UUID id
    );
}
