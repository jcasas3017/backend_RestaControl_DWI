package com.utp.restacontrol.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.Generated;
import org.hibernate.generator.EventType;

@Entity
@Table(name = "atenciones", schema = "public")
public class Atencion {

    @Id
    @Generated(event = EventType.INSERT)
    @Column(
        name = "id",
        nullable = false,
        insertable = false,
        updatable = false
    )
    private UUID id;

    @Generated(event = EventType.INSERT)
    @Column(
        name = "codigo",
        nullable = false,
        length = 20,
        insertable = false,
        updatable = false
    )
    private String codigo;

    @Column(name = "id_cliente", nullable = false)
    private UUID idCliente;

    @Column(name = "id_reserva")
    private UUID idReserva;

    @Column(name = "id_mesa", nullable = false)
    private UUID idMesa;

    @Column(name = "id_mozo", nullable = false)
    private UUID idMozo;

    @Column(name = "estado", length = 30)
    private String estado;

    @Column(name = "estado_pago", length = 30)
    private String estadoPago;

    @Column(name = "apertura_en", nullable = false)
    private LocalDateTime aperturaEn;

    @Column(name = "cierre_en")
    private LocalDateTime cierreEn;

    @Column(name = "total_pagado", precision = 10, scale = 2)
    private BigDecimal totalPagado;

    @Column(name = "propina", precision = 10, scale = 2)
    private BigDecimal propina;

    @Column(name = "fecha_creacion")
    private LocalDateTime fechaCreacion;

    @Column(name = "fecha_actualizacion")
    private LocalDateTime fechaActualizacion;

    public Atencion() {
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public UUID getIdCliente() {
        return idCliente;
    }

    public void setIdCliente(UUID idCliente) {
        this.idCliente = idCliente;
    }

    public UUID getIdReserva() {
        return idReserva;
    }

    public void setIdReserva(UUID idReserva) {
        this.idReserva = idReserva;
    }

    public UUID getIdMesa() {
        return idMesa;
    }

    public void setIdMesa(UUID idMesa) {
        this.idMesa = idMesa;
    }

    public UUID getIdMozo() {
        return idMozo;
    }

    public void setIdMozo(UUID idMozo) {
        this.idMozo = idMozo;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getEstadoPago() {
        return estadoPago;
    }

    public void setEstadoPago(String estadoPago) {
        this.estadoPago = estadoPago;
    }

    public LocalDateTime getAperturaEn() {
        return aperturaEn;
    }

    public void setAperturaEn(LocalDateTime aperturaEn) {
        this.aperturaEn = aperturaEn;
    }

    public LocalDateTime getCierreEn() {
        return cierreEn;
    }

    public void setCierreEn(LocalDateTime cierreEn) {
        this.cierreEn = cierreEn;
    }

    public BigDecimal getTotalPagado() {
        return totalPagado;
    }

    public void setTotalPagado(BigDecimal totalPagado) {
        this.totalPagado = totalPagado;
    }

    public BigDecimal getPropina() {
        return propina;
    }

    public void setPropina(BigDecimal propina) {
        this.propina = propina;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(LocalDateTime fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    public LocalDateTime getFechaActualizacion() {
        return fechaActualizacion;
    }

    public void setFechaActualizacion(LocalDateTime fechaActualizacion) {
        this.fechaActualizacion = fechaActualizacion;
    }
}