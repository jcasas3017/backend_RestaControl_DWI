package com.utp.restacontrol.dto;

import java.util.List;
import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

public record PedidoRequest(
        @NotNull UUID idAtencion,
        String notas,
        @NotEmpty List<@NotNull @Valid PedidoDetalleRequest> detalles
) {
}