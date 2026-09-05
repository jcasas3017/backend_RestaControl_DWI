package com.utp.restacontrol.dto;
import java.util.UUID;

public record CategoriaResponse (
    UUID id,
    String codigo,
    String nombre,
    Integer orden,
    Boolean activo
){
}
