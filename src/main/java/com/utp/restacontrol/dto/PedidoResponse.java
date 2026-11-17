package com.utp.restacontrol.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record PedidoResponse(
        UUID id,
        String codigo,
        UUID idAtencion,
        String estado,
        LocalDateTime creadoEn,
        BigDecimal total,
        List<PedidoDetalleResponse> detalles
) {
}
