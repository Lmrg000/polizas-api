package com.seguros.polizas.dto;

import com.seguros.polizas.enums.EstadoPoliza;
import com.seguros.polizas.enums.TipoPoliza;

import java.math.BigDecimal;
import java.time.LocalDate;

public class PolizaDTO {

    private String id;
    private TipoPoliza tipo;
    private EstadoPoliza estado;
    private String tomadorId;
    private String aseguradoId;
    private String beneficiarioId;
    private LocalDate fechaInicio;
    private LocalDate fechaFin;
    private BigDecimal canonMensual;
    private BigDecimal primaTotal;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public TipoPoliza getTipo() {
        return tipo;
    }

    public void setTipo(TipoPoliza tipo) {
        this.tipo = tipo;
    }

    public EstadoPoliza getEstado() {
        return estado;
    }

    public void setEstado(EstadoPoliza estado) {
        this.estado = estado;
    }

    public String getTomadorId() {
        return tomadorId;
    }

    public void setTomadorId(String tomadorId) {
        this.tomadorId = tomadorId;
    }

    public String getAseguradoId() {
        return aseguradoId;
    }

    public void setAseguradoId(String aseguradoId) {
        this.aseguradoId = aseguradoId;
    }

    public String getBeneficiarioId() {
        return beneficiarioId;
    }

    public void setBeneficiarioId(String beneficiarioId) {
        this.beneficiarioId = beneficiarioId;
    }

    public LocalDate getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(LocalDate fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public LocalDate getFechaFin() {
        return fechaFin;
    }

    public void setFechaFin(LocalDate fechaFin) {
        this.fechaFin = fechaFin;
    }

    public BigDecimal getCanonMensual() {
        return canonMensual;
    }

    public void setCanonMensual(BigDecimal canonMensual) {
        this.canonMensual = canonMensual;
    }

    public BigDecimal getPrimaTotal() {
        return primaTotal;
    }

    public void setPrimaTotal(BigDecimal primaTotal) {
        this.primaTotal = primaTotal;
    }
}
