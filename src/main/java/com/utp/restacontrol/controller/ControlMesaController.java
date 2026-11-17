package com.utp.restacontrol.controller;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.utp.restacontrol.dto.ControlMesaResponse;
import com.utp.restacontrol.service.ControlMesaService;

@RestController
@RequestMapping("/api/control-mesas")
public class ControlMesaController {

    private final ControlMesaService controlMesaService;

    public ControlMesaController(
            ControlMesaService controlMesaService
    ) {
        this.controlMesaService = controlMesaService;
    }

    @GetMapping
    public List<ControlMesaResponse> consultar(
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate fecha,

            @RequestParam
            @DateTimeFormat(pattern = "HH:mm")
            LocalTime hora
    ) {
        LocalDateTime fechaHora = LocalDateTime.of(fecha, hora);

        return controlMesaService.consultar(fechaHora);
    }
}
