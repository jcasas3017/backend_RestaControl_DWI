package com.utp.restacontrol.dto;

import java.util.UUID;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ComprobanteRequest(
        @NotNull UUID idAtencion,
        @NotBlank String tipoComprobante,
        @NotBlank String metodoPago
) {
}
