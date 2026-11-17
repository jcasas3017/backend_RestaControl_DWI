package com.utp.restacontrol.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

import com.utp.restacontrol.dto.AtencionRequest;
import com.utp.restacontrol.dto.AtencionResponse;
import com.utp.restacontrol.service.AtencionService;
import java.util.UUID;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import com.utp.restacontrol.dto.AtencionDetalleResponse;

@RestController
@RequestMapping("/api/atenciones")
public class AtencionController {

    private final AtencionService atencionService;

    public AtencionController(AtencionService atencionService) {
        this.atencionService = atencionService;
    }

    @PostMapping
    public ResponseEntity<AtencionResponse> ocuparMesa(
            @Valid @RequestBody AtencionRequest request
    ) {
        AtencionResponse respuesta = atencionService.ocuparMesa(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(respuesta);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AtencionDetalleResponse> obtenerDetalle(
            @PathVariable UUID id
    ) {
        AtencionDetalleResponse respuesta =
                atencionService.obtenerDetalle(id);

        return ResponseEntity.ok(respuesta);
    }

}