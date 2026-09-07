package com.utp.restacontrol.dto;

import java.math.BigDecimal;

public record ProductoRequest(
        String codigo,
        String nombre,
        String descripcion,
        BigDecimal precio,
        Integer stock,
        Integer stockMinimo,
        String unidad,
        Boolean activo
) {
}