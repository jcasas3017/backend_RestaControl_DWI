
package com.utp.restacontrol.controller;

import com.utp.restacontrol.dto.UsuarioRequest;
import com.utp.restacontrol.dto.UsuarioResponse;
import com.utp.restacontrol.service.UsuarioService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping
    public List<UsuarioResponse> listarUsuarios() {
        return usuarioService.listarUsuarios();
    }

    @GetMapping("/activos")
    public List<UsuarioResponse> listarUsuariosActivos() {
        return usuarioService.listarUsuariosActivos();
    }

    @GetMapping("/{id}")
    public UsuarioResponse buscarUsuarioPorId(@PathVariable UUID id) {
        return usuarioService.buscarUsuarioPorId(id);
    }

    @GetMapping("/codigo/{codigo}")
    public UsuarioResponse buscarUsuarioPorCodigo(
            @PathVariable String codigo) {
        return usuarioService.buscarPorCodigo(codigo);
    }

    @GetMapping("/username/{username}")
    public UsuarioResponse buscarUsuarioPorUsername(
            @PathVariable String username) {
        return usuarioService.buscarPorUsername(username);
    }

    @PostMapping
    public ResponseEntity<UsuarioResponse> registrarUsuario(
            @RequestBody UsuarioRequest request) {
        UsuarioResponse usuario = usuarioService.registrarUsuario(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(usuario);
    }

    @PutMapping("/{id}")
    public UsuarioResponse actualizarUsuario(
            @PathVariable UUID id,
            @RequestBody UsuarioRequest request) {
        return usuarioService.actualizarUsuario(id, request);
    }

    @PatchMapping("/{id}/estado")
    public UsuarioResponse actualizarEstado(
            @PathVariable UUID id,
            @RequestBody Map<String, Boolean> body) {
        return usuarioService.actualizarEstado(id, body.get("activo"));
    }
}
