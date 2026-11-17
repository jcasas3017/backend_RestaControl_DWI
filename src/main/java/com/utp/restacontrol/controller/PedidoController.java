package com.utp.restacontrol.controller;

import com.utp.restacontrol.dto.PedidoRequest;
import com.utp.restacontrol.dto.PedidoResponse;
import com.utp.restacontrol.service.PedidoService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;
import java.util.UUID;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@RestController
@RequestMapping("/api/pedidos")
public class PedidoController {

    private final PedidoService pedidoService;

    public PedidoController(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MOZO')")
    public ResponseEntity<PedidoResponse> registrarPedido(
            @Valid @RequestBody PedidoRequest request
    ) {
        PedidoResponse respuesta =
                pedidoService.registrarPedido(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(respuesta);
    }

    @GetMapping("/atencion/{idAtencion}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MOZO')")
    public ResponseEntity<List<PedidoResponse>> listarPorAtencion(
            @PathVariable UUID idAtencion
    ) {
        return ResponseEntity.ok(
                pedidoService.listarPorAtencion(idAtencion)
        );
    }

}
