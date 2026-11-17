package com.utp.restacontrol.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public record MesaResponse(
    UUID id,
    String codigo,
    Integer capacidad,
    String ubicacion,
    Boolean activa,
    String estado,
    LocalDateTime fecha_creacion,
    LocalDateTime fecha_actualizacion
) {
}
