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
@Table(name = "comprobantes", schema = "public")
public class Comprobante {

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
        name = "numero_comprobante",
        nullable = false,
        insertable = false,
        updatable = false
    )
    private String numeroComprobante;

    @Column(name = "id_atencion", nullable = false)
    private UUID idAtencion;

    @Column(name = "tipo_comprobante")
    private String tipoComprobante;

    @Column(name = "monto_subtotal", nullable = false, precision = 10, scale = 2)
    private BigDecimal montoSubtotal;

    @Column(name = "monto_igv", precision = 10, scale = 2)
    private BigDecimal montoIgv;

    @Column(name = "monto_descuento", precision = 10, scale = 2)
    private BigDecimal montoDescuento;

    @Column(name = "monto_total", nullable = false, precision = 10, scale = 2)
    private BigDecimal montoTotal;

    @Column(name = "metodo_pago")
    private String metodoPago;

    @Column(name = "estado")
    private String estado;

    @Column(name = "emitido_por", nullable = false)
    private UUID emitidoPor;

    @Generated(event = EventType.INSERT)
    @Column(
        name = "fecha_emision",
        insertable = false,
        updatable = false
    )
    private LocalDateTime fechaEmision;

    @Generated(event = {EventType.INSERT, EventType.UPDATE})
    @Column(
        name = "fecha_actualizacion",
        insertable = false,
        updatable = false
    )
    private LocalDateTime fechaActualizacion;

    public Comprobante() {
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public String getNumeroComprobante() { return numeroComprobante; }
    public void setNumeroComprobante(String numeroComprobante) {
        this.numeroComprobante = numeroComprobante;
    }

    public UUID getIdAtencion() { return idAtencion; }
    public void setIdAtencion(UUID idAtencion) {
        this.idAtencion = idAtencion;
    }

    public String getTipoComprobante() { return tipoComprobante; }
    public void setTipoComprobante(String tipoComprobante) {
        this.tipoComprobante = tipoComprobante;
    }

    public BigDecimal getMontoSubtotal() { return montoSubtotal; }
    public void setMontoSubtotal(BigDecimal montoSubtotal) {
        this.montoSubtotal = montoSubtotal;
    }

    public BigDecimal getMontoIgv() { return montoIgv; }
    public void setMontoIgv(BigDecimal montoIgv) {
        this.montoIgv = montoIgv;
    }

    public BigDecimal getMontoDescuento() { return montoDescuento; }
    public void setMontoDescuento(BigDecimal montoDescuento) {
        this.montoDescuento = montoDescuento;
    }

    public BigDecimal getMontoTotal() { return montoTotal; }
    public void setMontoTotal(BigDecimal montoTotal) {
        this.montoTotal = montoTotal;
    }

    public String getMetodoPago() { return metodoPago; }
    public void setMetodoPago(String metodoPago) {
        this.metodoPago = metodoPago;
    }

    public String getEstado() { return estado; }
    public void setEstado(String estado) {
        this.estado = estado;
    }

    public UUID getEmitidoPor() { return emitidoPor; }
    public void setEmitidoPor(UUID emitidoPor) {
        this.emitidoPor = emitidoPor;
    }

    public LocalDateTime getFechaEmision() { return fechaEmision; }
    public void setFechaEmision(LocalDateTime fechaEmision) {
        this.fechaEmision = fechaEmision;
    }

    public LocalDateTime getFechaActualizacion() {
        return fechaActualizacion;
    }
    public void setFechaActualizacion(LocalDateTime fechaActualizacion) {
        this.fechaActualizacion = fechaActualizacion;
    }
}
