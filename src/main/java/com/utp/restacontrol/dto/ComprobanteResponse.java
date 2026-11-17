package com.utp.restacontrol.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record ComprobanteResponse(
        UUID id,
        String numeroComprobante,
        UUID idAtencion,
        String tipoComprobante,
        String metodoPago,
        BigDecimal montoSubtotal,
        BigDecimal montoIgv,
        BigDecimal montoDescuento,
        BigDecimal montoTotal,
        String estado,
        LocalDateTime fechaEmision
) {
}
