
package com.utp.restacontrol.service;

import com.utp.restacontrol.dto.UsuarioRequest;
import com.utp.restacontrol.dto.UsuarioResponse;
import com.utp.restacontrol.exception.RecursoNoEncontradoException;
import com.utp.restacontrol.model.Rol;
import com.utp.restacontrol.model.Usuario;
import com.utp.restacontrol.repository.RolRepository;
import com.utp.restacontrol.repository.UsuarioRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(
            UsuarioRepository usuarioRepository,
            RolRepository rolRepository,
            PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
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
    public List<UsuarioResponse> listarUsuariosActivos() {
        return usuarioRepository.findByActivoTrue()
                .stream()
                .map(this::convertirAResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public UsuarioResponse buscarUsuarioPorId(UUID id) {
        return convertirAResponse(obtenerUsuario(id));
    }

    @Transactional(readOnly = true)
    public UsuarioResponse buscarPorCodigo(String codigo) {
        Usuario usuario = usuarioRepository.findByCodigoIgnoreCase(codigo)
                .orElseThrow(() ->
                        new RecursoNoEncontradoException(
                                "Usuario no encontrado"));
        return convertirAResponse(usuario);
    }

    @Transactional(readOnly = true)
    public UsuarioResponse buscarPorUsername(String username) {
        Usuario usuario = usuarioRepository.findByUsername(username)
                .orElseThrow(() ->
                        new RecursoNoEncontradoException(
                                "Usuario no encontrado"));
        return convertirAResponse(usuario);
    }

    public UsuarioResponse registrarUsuario(UsuarioRequest request) {
        Rol rol = obtenerRol(request.rol());

        Usuario usuario = new Usuario();
        usuario.setCodigo(request.codigo());
        usuario.setNombres(request.nombres());
        usuario.setApellidos(request.apellidos());
        usuario.setUsername(request.username());
        usuario.setPassword(passwordEncoder.encode(request.password()));
        usuario.setRol(rol.getNombre());
        usuario.setActivo(request.activo() != null ? request.activo() : true);

        LocalDateTime ahora = LocalDateTime.now();
        usuario.setFechaCreacion(ahora);
        usuario.setFechaActualizacion(ahora);
        usuario.getRoles().add(rol);

        return convertirAResponse(usuarioRepository.save(usuario));
    }

    public UsuarioResponse actualizarUsuario(
            UUID id,
            UsuarioRequest request) {
        Usuario usuario = obtenerUsuario(id);
        Rol rol = obtenerRol(request.rol());

        usuario.setCodigo(request.codigo());
        usuario.setNombres(request.nombres());
        usuario.setApellidos(request.apellidos());
        usuario.setUsername(request.username());
        usuario.setActivo(request.activo() != null
                ? request.activo()
                : usuario.getActivo());
        usuario.setRol(rol.getNombre());

        if (request.password() != null && !request.password().isBlank()) {
            usuario.setPassword(passwordEncoder.encode(request.password()));
        }

        usuario.getRoles().clear();
        usuario.getRoles().add(rol);
        usuario.setFechaActualizacion(LocalDateTime.now());

        return convertirAResponse(usuarioRepository.save(usuario));
    }

    public UsuarioResponse actualizarEstado(UUID id, Boolean activo) {
        if (activo == null) {
            throw new IllegalArgumentException(
                    "El campo activo es obligatorio");
        }

        Usuario usuario = obtenerUsuario(id);
        usuario.setActivo(activo);
        usuario.setFechaActualizacion(LocalDateTime.now());

        return convertirAResponse(usuarioRepository.save(usuario));
    }

    private Usuario obtenerUsuario(UUID id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() ->
                        new RecursoNoEncontradoException(
                                "Usuario no encontrado"));
    }

    private Rol obtenerRol(String nombre) {
        return rolRepository.findByNombre(nombre)
                .orElseThrow(() ->
                        new RecursoNoEncontradoException(
                                "Rol no encontrado: " + nombre));
    }

    private UsuarioResponse convertirAResponse(Usuario usuario) {
        return new UsuarioResponse(
                usuario.getId(),
                usuario.getCodigo(),
                usuario.getNombres(),
                usuario.getApellidos(),
                usuario.getUsername(),
                usuario.getRol(),
                usuario.getActivo(),
                usuario.getFechaCreacion() != null
                        ? usuario.getFechaCreacion().toLocalDate()
                        : null,
                usuario.getFechaActualizacion() != null
                        ? usuario.getFechaActualizacion().toLocalDate()
                        : null
        );
    }
}
