package com.utp.restacontrol.dto;

public record ClienteRequest(
        String codigo,
        String nombres,
        String apellidos,
        String documento,
        String telefono,
        String email,
        String direccion
) {}

