
package com.utp.restacontrol.service;

import com.utp.restacontrol.dto.UsuarioRequest;
import com.utp.restacontrol.dto.UsuarioResponse;
import com.utp.restacontrol.exception.RecursoNoEncontradoException;
import com.utp.restacontrol.model.Usuario;
import com.utp.restacontrol.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public List<UsuarioResponse> listarUsuarios() {
        return usuarioRepository.findAll()
                .stream()
                .map(this::convertirAResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public UsuarioResponse buscarUsuarioPorId(UUID id) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() ->
                        new RecursoNoEncontradoException(
                                "Usuario no encontrado"
                        ));

        return convertirAResponse(usuario);
    }

    @Transactional(readOnly = true)
    public UsuarioResponse buscarPorCodigo(String codigo) {
        Usuario usuario = usuarioRepository.findByCodigo(codigo)
                .orElseThrow(() ->
                        new RecursoNoEncontradoException(
                                "Usuario no encontrado"
                        ));

        return convertirAResponse(usuario);
    }

    public UsuarioResponse registrarUsuario(UsuarioRequest request) {
        Usuario usuario = new Usuario();

        usuario.setId(UUID.randomUUID());
        usuario.setCodigo(request.codigo());
        usuario.setNombres(request.nombres());
        usuario.setApellidos(request.apellidos());
        usuario.setUsername(request.username());

        if (request.password() == null || request.password().isBlank()) {
            throw new IllegalArgumentException(
                    "La contraseña es obligatoria"
            );
        }

        usuario.setPassword(
                passwordEncoder.encode(request.password())
        );

        usuario.setRol(request.rol());
        usuario.setActivo(
                request.activo() != null ? request.activo() : true
        );

        LocalDateTime ahora = LocalDateTime.now();
        usuario.setFechaCreacion(ahora);
        usuario.setFechaActualizacion(ahora);

        Usuario guardado = usuarioRepository.save(usuario);

        return convertirAResponse(guardado);
    }

    public UsuarioResponse actualizarUsuario(
            UUID id,
            UsuarioRequest request
    ) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() ->
                        new RecursoNoEncontradoException(
                                "Usuario no encontrado"
                        ));

        usuario.setCodigo(request.codigo());
        usuario.setNombres(request.nombres());
        usuario.setApellidos(request.apellidos());
        usuario.setUsername(request.username());
        usuario.setRol(request.rol());

        if (request.password() != null
                && !request.password().isBlank()) {
            usuario.setPassword(
                    passwordEncoder.encode(request.password())
            );
        }

        if (request.activo() != null) {
            usuario.setActivo(request.activo());
        }

        usuario.setFechaActualizacion(LocalDateTime.now());

        Usuario actualizado = usuarioRepository.save(usuario);

        return convertirAResponse(actualizado);
    }

    private UsuarioResponse convertirAResponse(Usuario usuario) {
        LocalDate fechaCreacion = usuario.getFechaCreacion() != null
                ? usuario.getFechaCreacion().toLocalDate()
                : null;

        LocalDate fechaActualizacion =
                usuario.getFechaActualizacion() != null
                        ? usuario.getFechaActualizacion().toLocalDate()
                        : null;

        return new UsuarioResponse(
                usuario.getId(),
                usuario.getCodigo(),
                usuario.getNombres(),
                usuario.getApellidos(),
                usuario.getUsername(),
                null,
                usuario.getRol(),
                usuario.getActivo(),
                fechaCreacion,
                fechaActualizacion
        );
    }
}
