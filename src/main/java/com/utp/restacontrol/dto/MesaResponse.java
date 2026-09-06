package com.utp.restacontrol.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record MesaResponse (
    UUID id,
    String codigo,
    Integer capacidad,
    String ubicacion,
    Boolean activa,
    String estado,
    LocalDate fecha_creacion,
    LocalDate fecha_actualizacion   
){

}
