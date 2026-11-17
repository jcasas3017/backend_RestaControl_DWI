package com.utp.restacontrol.controller;

import com.utp.restacontrol.dto.ComprobanteRequest;
import com.utp.restacontrol.dto.ComprobanteResponse;
import com.utp.restacontrol.service.ComprobanteService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/comprobantes")
public class ComprobanteController {

    private final ComprobanteService comprobanteService;

    public ComprobanteController(
            ComprobanteService comprobanteService
    ) {
        this.comprobanteService = comprobanteService;
    }

    @PostMapping("/cobrar")
    @PreAuthorize("hasAnyRole('ADMIN', 'MOZO')")
    public ResponseEntity<ComprobanteResponse> cobrar(
            @Valid @RequestBody ComprobanteRequest request
    ) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(comprobanteService.cobrarMesa(request));
    }
}
