package com.utp.restacontrol.service;

import com.utp.restacontrol.dto.UsuarioRequest;
import com.utp.restacontrol.dto.UsuarioResponse;
import com.utp.restacontrol.exception.RecursoNoEncontradoException;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class UsuarioService {

    private final List<UsuarioResponse> usuarios = new ArrayList<>();


    public UsuarioService() {

        usuarios.add(
                new UsuarioResponse(
                        UUID.randomUUID(),
                        "USR001",
                        "Juan",
                        "Perez Garcia",
                        "jperez",
                        "123456",
                        "ADMIN",
                        true,
                        LocalDate.now(),
                        LocalDate.now()
                )
        );

        usuarios.add(
                new UsuarioResponse(
                        UUID.randomUUID(),
                        "USR002",
                        "Maria",
                        "Lopez Torres",
                        "mlopez",
                        "123456",
                        "MESERO",
                        true,
                        LocalDate.now(),
                        LocalDate.now()
                )
        );
    }
    public List<UsuarioResponse> listarUsuarios() {
        return usuarios;
    }

    public UsuarioResponse buscarUsuarioPorId(UUID id) {
        return usuarios.stream()
                .filter(usuario -> usuario.id().equals(id))
                .findFirst()
                .orElseThrow(() ->
                        new RecursoNoEncontradoException("Usuario no encontrado"));
    }

    public UsuarioResponse buscarPorCodigo(String codigo) {
        return usuarios.stream()
                .filter(usuario -> usuario.codigo().equalsIgnoreCase(codigo))
                .findFirst()
                .orElseThrow(() ->
                        new RecursoNoEncontradoException("Usuario no encontrado"));
    }

    public UsuarioResponse registrarUsuario(UsuarioRequest request) {

        UUID id = UUID.randomUUID();
        LocalDate ahora = LocalDate.now();

        UsuarioResponse usuario = new UsuarioResponse(
                id,
                request.codigo(),
                request.nombres(),
                request.apellidos(),
                request.username(),
                request.password(),
                request.rol(),
                request.activo(),
                ahora,
                ahora
        );

        usuarios.add(usuario);

        return usuario;
    }

    public UsuarioResponse actualizarUsuario(
            UUID id,
            UsuarioRequest request) {

        UsuarioResponse actual = buscarUsuarioPorId(id);

        int posicion = usuarios.indexOf(actual);

        UsuarioResponse actualizado = new UsuarioResponse(
                id,
                request.codigo(),
                request.nombres(),
                request.apellidos(),
                request.username(),
                request.password(),
                request.rol(),
                request.activo(),
                actual.fechaCreacion(),
                LocalDate.now()
        );

        usuarios.set(posicion, actualizado);

        return actualizado;
    }
}
