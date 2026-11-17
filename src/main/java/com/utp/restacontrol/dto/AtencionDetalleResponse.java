package com.utp.restacontrol.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public record AtencionDetalleResponse(
        UUID id,
        String codigo,
        UUID idMesa,
        String mesa,
        UUID idCliente,
        String cliente,
        UUID idMozo,
        String mozo,
        UUID idReserva,
        String estado,
        String estadoPago,
        LocalDateTime aperturaEn,
        LocalDateTime cierreEn
) {
}
