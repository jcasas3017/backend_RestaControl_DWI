package com.utp.restacontrol.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public record AtencionResponse(
        UUID id,
        String codigo,
        UUID idMesa,
        UUID idCliente,
        UUID idMozo,
        UUID idReserva,
        String estado,
        String estadoPago,
        LocalDateTime aperturaEn
) {
}
