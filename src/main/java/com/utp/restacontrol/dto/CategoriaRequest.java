package com.utp.restacontrol.dto;

public record CategoriaRequest(
        String codigo,
        String nombre,
        Integer orden,
        Boolean activo
) {
}