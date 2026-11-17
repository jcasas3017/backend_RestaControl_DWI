package com.utp.restacontrol.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PatchMapping;

import com.utp.restacontrol.dto.MesaRequest;
import com.utp.restacontrol.dto.MesaResponse;
import com.utp.restacontrol.service.MesaService;

@RestController
@RequestMapping("/api/mesas")
public class MesaController {

    @Autowired
    private MesaService mesaService;

    @GetMapping
    public List<MesaResponse> listarMesas() {
        return mesaService.listarMesas();
    }

    @GetMapping("/{id}")
    public MesaResponse buscarMesaPorId(
            @PathVariable UUID id) {

        return mesaService.buscarMesaPorId(id);
    }

    @GetMapping("/codigo/{codigo}")
    public MesaResponse buscarMesaPorCodigo(
            @PathVariable String codigo) {

        return mesaService.buscarPorCodigo(codigo);
    }

    @PostMapping
    public ResponseEntity<MesaResponse> registrarMesa(
            @RequestBody MesaRequest request) {

        MesaResponse mesa =
                mesaService.registrarMesa(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(mesa);
    }

    @PutMapping("/{id}")
    public MesaResponse actualizarMesa(
            @PathVariable UUID id,
            @RequestBody MesaRequest request) {

        return mesaService.actualizarMesa(id, request);
    }

    @PatchMapping("/{id}/estado")
    public MesaResponse cambiarEstadoMesa(@PathVariable UUID id) {
        return mesaService.cambiarEstadoMesa(id);
    }

}