package com.utp.restacontrol.dto;

import java.util.UUID;

import jakarta.validation.constraints.NotNull;

public record AtencionRequest(
        @NotNull UUID idMesa,
        @NotNull UUID idCliente,
        @NotNull UUID idMozo,
        UUID idReserva
) {
}
