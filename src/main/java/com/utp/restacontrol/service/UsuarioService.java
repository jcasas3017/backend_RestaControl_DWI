package com.utp.restacontrol.service;

import com.utp.restacontrol.dto.UsuarioRequest;
import com.utp.restacontrol.dto.UsuarioResponse;
import com.utp.restacontrol.exception.RecursoNoEncontradoException;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.utp.restacontrol.model.Rol;
import com.utp.restacontrol.model.Usuario;
import com.utp.restacontrol.repository.UsuarioRepository;
import com.utp.restacontrol.repository.RolRepository;
import org.springframework.security.crypto.password.PasswordEncoder;


@Service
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

        public List<UsuarioResponse> listarUsuarios() {
        return usuarioRepository.findAll()
                .stream()
                .map(this::convertirAResponse)
                .toList();
        }

        public UsuarioResponse buscarUsuarioPorId(UUID id) {
                Usuario usuario = usuarioRepository.findById(id)
                        .orElseThrow(() ->
                                new RecursoNoEncontradoException(
                                        "Usuario no encontrado"
                                )
                        );

                return convertirAResponse(usuario);
        }

        public UsuarioResponse buscarPorCodigo(String codigo) {
                Usuario usuario = usuarioRepository.findByCodigoIgnoreCase(codigo)
                        .orElseThrow(() ->
                                new RecursoNoEncontradoException(
                                        "Usuario no encontrado"
                                )
                        );

                return convertirAResponse(usuario);
        }

        public UsuarioResponse registrarUsuario(UsuarioRequest request) {

                Rol rol = rolRepository.findByNombre(request.rol())
                        .orElseThrow(() ->
                                new RecursoNoEncontradoException(
                                        "Rol no encontrado: " + request.rol()
                                )
                        );

                Usuario usuario = new Usuario();

                usuario.setCodigo(request.codigo());
                usuario.setNombres(request.nombres());
                usuario.setApellidos(request.apellidos());
                usuario.setUsername(request.username());

                // Cifrar la contraseña antes de guardarla
                usuario.setPassword(
                        passwordEncoder.encode(request.password())
                );

                usuario.setRol(rol.getNombre());
                usuario.setActivo(request.activo());

                LocalDateTime ahora = LocalDateTime.now();

                usuario.setFechaCreacion(ahora);
                usuario.setFechaActualizacion(ahora);

                // Relación ManyToMany utilizada por Spring Security
                usuario.getRoles().add(rol);

                Usuario guardado = usuarioRepository.save(usuario);

                return convertirAResponse(guardado);
        }

        public UsuarioResponse actualizarUsuario(
                UUID id,
                UsuarioRequest request) {

        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() ->
                        new RecursoNoEncontradoException(
                                "Usuario no encontrado"
                        )
                );

        Rol rol = rolRepository.findByNombre(request.rol())
                .orElseThrow(() ->
                        new RecursoNoEncontradoException(
                                "Rol no encontrado: " + request.rol()
                        )
                );

        usuario.setCodigo(request.codigo());
        usuario.setNombres(request.nombres());
        usuario.setApellidos(request.apellidos());
        usuario.setUsername(request.username());
        usuario.setActivo(request.activo());
        usuario.setRol(rol.getNombre());

        // Solo actualizar la contraseña si se proporciona una nueva
        if (request.password() != null
                && !request.password().isBlank()) {

                usuario.setPassword(
                        passwordEncoder.encode(request.password())
                );
        }

        // Actualizar los roles utilizados por JWT
        usuario.getRoles().clear();
        usuario.getRoles().add(rol);

        // Conservar fechaCreacion y actualizar solo esta fecha
        usuario.setFechaActualizacion(LocalDateTime.now());

        Usuario actualizado = usuarioRepository.save(usuario);

        return convertirAResponse(actualizado);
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
