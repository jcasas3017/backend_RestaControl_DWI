package com.utp.restacontrol.controller;

import com.utp.restacontrol.dto.UsuarioRequest;
import com.utp.restacontrol.dto.UsuarioResponse;
import com.utp.restacontrol.service.UsuarioService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/usuarios")
@PreAuthorize("hasRole('ADMIN')")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping
    public List<UsuarioResponse> listarUsuarios() {
        return usuarioService.listarUsuarios();
    }

    @GetMapping("/{id}")
    public UsuarioResponse buscarUsuarioPorId(
            @PathVariable UUID id) {

        return usuarioService.buscarUsuarioPorId(id);
    }

    @GetMapping("/codigo/{codigo}")
    public UsuarioResponse buscarUsuarioPorCodigo(
            @PathVariable String codigo) {

        return usuarioService.buscarPorCodigo(codigo);
    }

    @PostMapping
    public ResponseEntity<UsuarioResponse> registrarUsuario(
            @RequestBody UsuarioRequest request) {

        UsuarioResponse usuario =
                usuarioService.registrarUsuario(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(usuario);
    }

    @PutMapping("/{id}")
    public UsuarioResponse actualizarUsuario(
            @PathVariable UUID id,
            @RequestBody UsuarioRequest request,
            Authentication authentication) {

        return usuarioService.actualizarUsuario(
                id,
                request,
                authentication.getName()
        );
    }

    @PatchMapping("/{id}/estado")
    public UsuarioResponse cambiarEstadoUsuario(
            @PathVariable UUID id,
            Authentication authentication) {

        return usuarioService.cambiarEstadoUsuario(id, authentication);
    }
}