package com.utp.restacontrol.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record PlatoResponse(
        UUID id,
        String codigo,
        UUID idCategoria,
        String nombre,
        String descripcion,
        BigDecimal precio,
        Boolean disponible,
        Boolean activo
) {
}
