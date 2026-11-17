package com.utp.restacontrol.dto;

public record MesaRequest(
    String codigo,
    Integer capacidad,
    String ubicacion,
    Boolean activa,
    String estado
) {
}
