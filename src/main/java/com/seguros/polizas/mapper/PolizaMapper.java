package com.seguros.polizas.mapper;

import com.seguros.polizas.dto.PolizaDTO;
import com.seguros.polizas.dto.RiesgoDTO;
import com.seguros.polizas.model.Poliza;
import com.seguros.polizas.model.Riesgo;
import org.springframework.stereotype.Component;

@Component
public class PolizaMapper {

    public PolizaDTO toDTO(Poliza poliza) {
        PolizaDTO dto = new PolizaDTO();
        dto.setId(poliza.getId());
        dto.setTipo(poliza.getTipo());
        dto.setEstado(poliza.getEstado());
        dto.setTomadorId(poliza.getTomadorId());
        dto.setAseguradoId(poliza.getAseguradoId());
        dto.setBeneficiarioId(poliza.getBeneficiarioId());
        dto.setFechaInicio(poliza.getFechaInicio());
        dto.setFechaFin(poliza.getFechaFin());
        dto.setCanonMensual(poliza.getCanonMensual());
        dto.setPrimaTotal(poliza.getPrimaTotal());
        return dto;
    }

    public RiesgoDTO toDTO(Riesgo riesgo) {
        RiesgoDTO dto = new RiesgoDTO();
        dto.setId(riesgo.getId());
        dto.setPolizaId(riesgo.getPoliza().getId());
        dto.setEstado(riesgo.getEstado());
        dto.setDescripcion(riesgo.getDescripcion());
        dto.setFechaInclusion(riesgo.getFechaInclusion());
        dto.setFechaCancelacion(riesgo.getFechaCancelacion());
        return dto;
    }

    public Riesgo toEntity(RiesgoDTO dto) {
        Riesgo riesgo = new Riesgo();
        riesgo.setDescripcion(dto.getDescripcion());
        riesgo.setFechaInclusion(dto.getFechaInclusion() != null ? dto.getFechaInclusion() : java.time.LocalDate.now());
        return riesgo;
    }
}
