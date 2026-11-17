package com.utp.restacontrol.service;

import com.utp.restacontrol.dto.UsuarioRequest;
import com.utp.restacontrol.dto.UsuarioResponse;
import com.utp.restacontrol.exception.RecursoNoEncontradoException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import com.utp.restacontrol.model.Rol;
import com.utp.restacontrol.model.Usuario;
import com.utp.restacontrol.repository.UsuarioRepository;
import com.utp.restacontrol.repository.RolRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.core.Authentication;
import com.utp.restacontrol.exception.RecursoDuplicadoException;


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

                 validarDatosUsuario(request);
                

                if (request.codigo() == null || request.codigo().isBlank()) {
                throw new IllegalArgumentException("El código es obligatorio.");
                }

                if (request.username() == null || request.username().isBlank()) {
                throw new IllegalArgumentException("El nombre de usuario es obligatorio.");
                }

                if (request.password() == null || request.password().isBlank()) {
                throw new IllegalArgumentException("La contraseña es obligatoria.");
                }

                if (usuarioRepository.existsByCodigoIgnoreCase(request.codigo().trim())) {
                throw new RecursoDuplicadoException(
                        "Ya existe un usuario con ese código."
                );
                }

                if (usuarioRepository.existsByUsernameIgnoreCase(request.username().trim())) {
                throw new RecursoDuplicadoException(
                        "Ya existe un usuario con ese username."
                );
                }


                Rol rol = rolRepository.findByNombre(request.rol())
                        .orElseThrow(() ->
                                new RecursoNoEncontradoException(
                                        "Rol no encontrado: " + request.rol()
                                )
                        );

                Usuario usuario = new Usuario();

                usuario.setCodigo(request.codigo().trim());
                usuario.setNombres(request.nombres());
                usuario.setApellidos(request.apellidos());
                usuario.setUsername(request.username().trim());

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
                UsuarioRequest request,
                String usernameAutenticado) {

        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() ->
                        new RecursoNoEncontradoException(
                                "Usuario no encontrado"
                        )
                );
                validarDatosUsuario(request);
                
                if (request.codigo() == null || request.codigo().isBlank()) {
                throw new IllegalArgumentException("El código es obligatorio.");
                }

                if (request.username() == null || request.username().isBlank()) {
                throw new IllegalArgumentException("El nombre de usuario es obligatorio.");
                }

                
                if (usuarioRepository.existsByCodigoIgnoreCaseAndIdNot(
                        request.codigo().trim(), id)) {

                throw new RecursoDuplicadoException(
                        "Ya existe otro usuario con ese código."
                );
                }

                if (usuarioRepository.existsByUsernameIgnoreCaseAndIdNot(
                        request.username().trim(), id)) {

                throw new RecursoDuplicadoException(
                        "Ya existe otro usuario con ese username."
                );
                }


        // Impedir que el administrador inactive su propia cuenta
        if (usuario.getUsername().equalsIgnoreCase(usernameAutenticado)
                        && !Boolean.TRUE.equals(request.activo())) {

                throw new IllegalArgumentException(
                        "No puedes inactivar tu propia cuenta."
                );
        }

        if (usuario.getUsername().equalsIgnoreCase(usernameAutenticado)
                && !"ROLE_ADMIN".equals(request.rol())) {

        throw new IllegalArgumentException(
                "No puedes quitarte tu propio rol de administrador."
        );
        }

        Rol rol = rolRepository.findByNombre(request.rol())
                .orElseThrow(() ->
                        new RecursoNoEncontradoException(
                                "Rol no encontrado: " + request.rol()
                        )
                );

        usuario.setCodigo(request.codigo().trim());
        usuario.setNombres(request.nombres());
        usuario.setApellidos(request.apellidos());
        usuario.setUsername(request.username().trim());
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

    
        private void validarDatosUsuario(UsuarioRequest request) {

                if (request == null) {
                        throw new IllegalArgumentException(
                                "Los datos del usuario son obligatorios."
                        );
                }

                if (request.nombres() == null || request.nombres().isBlank()) {
                        throw new IllegalArgumentException(
                                "Los nombres son obligatorios."
                        );
                }

                if (request.apellidos() == null || request.apellidos().isBlank()) {
                        throw new IllegalArgumentException(
                                "Los apellidos son obligatorios."
                        );
                }

                if (request.rol() == null || request.rol().isBlank()) {
                        throw new IllegalArgumentException(
                                "El rol es obligatorio."
                        );
                }

                if (request.activo() == null) {
                        throw new IllegalArgumentException(
                                "El estado activo es obligatorio."
                        );
                }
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

        public UsuarioResponse cambiarEstadoUsuario(
                UUID id,
                Authentication authentication) {

        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() ->
                        new RecursoNoEncontradoException(
                                "Usuario no encontrado"
                        )
                );

        boolean estaActivo = Boolean.TRUE.equals(usuario.getActivo());

        // Evitar que el administrador inactive su propia cuenta
        if (estaActivo
                && authentication != null
                && usuario.getUsername().equalsIgnoreCase(authentication.getName())) {

                throw new IllegalArgumentException(
                        "No puedes inactivar tu propia cuenta."
                );
        }

        usuario.setActivo(!estaActivo);
        usuario.setFechaActualizacion(LocalDateTime.now());

        Usuario actualizado = usuarioRepository.save(usuario);

        return convertirAResponse(actualizado);
        }

}
