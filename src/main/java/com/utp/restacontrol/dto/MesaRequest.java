package com.utp.restacontrol.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record MesaRequest(
    String codigo,
    UUID idMesa,
    Integer capacidad,
    String ubicacion,
    Boolean activa,
    String estado,
    LocalDate fecha_creacion,
    LocalDate fecha_actualizacion    
) {
    

}
