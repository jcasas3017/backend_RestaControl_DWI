package com.utp.restacontrol.dto;

import java.util.UUID;

public record ClienteResponse(
        UUID id,
        String codigo,
        String nombres,
        String apellidos,
        String documento,
        String telefono,
        String email,
        String direccion,
        Boolean activo
) {}