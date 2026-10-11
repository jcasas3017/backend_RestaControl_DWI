package com.utp.restacontrol.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.DeleteMapping;

import com.utp.restacontrol.dto.PlatoRequest;
import com.utp.restacontrol.dto.PlatoResponse;
import com.utp.restacontrol.service.PlatoService;

import org.springframework.security.access.prepost.PreAuthorize;

@RestController
@RequestMapping("/api/platos")
public class PlatoController {

    @Autowired
    private PlatoService platoService;

    @GetMapping
    public List<PlatoResponse> listarPlatos() {
        return platoService.listarPlatos();
    }

    @GetMapping("/{id}")
    public PlatoResponse buscarPlatoPorId(
            @PathVariable UUID id) {

        return platoService.buscarPlatoPorId(id);
    }

    @GetMapping("/codigo/{codigo}")
    public PlatoResponse buscarPlatoPorCodigo(
            @PathVariable String codigo) {

        return platoService.buscarPorCodigo(codigo);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<PlatoResponse> registrarPlato(
            @RequestBody PlatoRequest request) {

        PlatoResponse plato =
                platoService.registrarPlato(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(plato);
    }

    @PutMapping("/{id}")
    public PlatoResponse actualizarPlato(
            @PathVariable UUID id,
            @RequestBody PlatoRequest request) {

        return platoService.actualizarPlato(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarPlato(
            @PathVariable UUID id) {

        platoService.eliminarPlato(id);

        return ResponseEntity.noContent().build();
    }
    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/{id}/estado")
    public PlatoResponse cambiarEstadoPlato(
            @PathVariable UUID id) {

        return platoService.cambiarEstadoPlato(id);
    }
}
