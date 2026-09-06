package com.utp.restacontrol.dto;

import java.time.LocalDate;
import java.util.UUID;

public record UsuarioResponse(
        UUID id,
        String codigo,
        String nombres,
        String apellidos,
        String username,
        String password,
        String rol,
        Boolean activo,
        LocalDate fechaCreacion,
        LocalDate fechaActualizacion
) {
}