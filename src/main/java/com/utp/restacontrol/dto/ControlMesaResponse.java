package com.utp.restacontrol.dto;

import java.util.UUID;

public record ControlMesaResponse(
        UUID id,
        String codigo,
        Integer capacidad,
        String ubicacion,
        Boolean activa,
        String estado,
        String estadoVisual,
        UUID idAtencion,
        UUID idReserva
) {
}
