package com.utp.restacontrol.dto;

import java.util.UUID;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record PedidoDetalleRequest(
        @NotNull UUID idPlato,
        @NotNull @Min(1) Integer cantidad,
        String observaciones
) {
}