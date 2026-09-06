package com.utp.restacontrol.dto;
import java.time.LocalDate;
import java.util.UUID;

public record MesaRequest(
    String codigo,
    Integer capacidad,
    String ubicacion,
    Boolean activa,
    String estado,
    LocalDate fecha_creacion,
    LocalDate fecha_actualizacion    
) {
    

}
