package com.utp.restacontrol.dto;

public record UsuarioRequest(
        String codigo,
        String nombres,
        String apellidos,
        String username,
        String password,
        String rol,
        Boolean activo
) {
}