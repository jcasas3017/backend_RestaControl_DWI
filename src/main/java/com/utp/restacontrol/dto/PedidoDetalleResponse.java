package com.utp.restacontrol.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record PedidoDetalleResponse(
        UUID id,
        UUID idPlato,
        String plato,
        Integer cantidad,
        BigDecimal precioUnitario,
        BigDecimal subtotal,
        String estadoCocina
) {
}