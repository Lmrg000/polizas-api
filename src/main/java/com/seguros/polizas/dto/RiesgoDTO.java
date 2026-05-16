package com.seguros.polizas.dto;

import com.seguros.polizas.enums.EstadoRiesgo;

import java.time.LocalDate;

public class RiesgoDTO {

    private String id;
    private String polizaId;
    private EstadoRiesgo estado;
    private String descripcion;
    private LocalDate fechaInclusion;
    private LocalDate fechaCancelacion;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getPolizaId() {
        return polizaId;
    }

    public void setPolizaId(String polizaId) {
        this.polizaId = polizaId;
    }

    public EstadoRiesgo getEstado() {
        return estado;
    }

    public void setEstado(EstadoRiesgo estado) {
        this.estado = estado;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public LocalDate getFechaInclusion() {
        return fechaInclusion;
    }

    public void setFechaInclusion(LocalDate fechaInclusion) {
        this.fechaInclusion = fechaInclusion;
    }

    public LocalDate getFechaCancelacion() {
        return fechaCancelacion;
    }

    public void setFechaCancelacion(LocalDate fechaCancelacion) {
        this.fechaCancelacion = fechaCancelacion;
    }
}
