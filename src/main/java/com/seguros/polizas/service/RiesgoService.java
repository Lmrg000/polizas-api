package com.seguros.polizas.service;

import com.seguros.polizas.dto.RiesgoDTO;
import com.seguros.polizas.enums.EstadoRiesgo;
import com.seguros.polizas.exception.BusinessException;
import com.seguros.polizas.mapper.PolizaMapper;
import com.seguros.polizas.model.Riesgo;
import com.seguros.polizas.repository.RiesgoRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
public class RiesgoService {

    private final RiesgoRepository riesgoRepository;
    private final PolizaMapper mapper;

    public RiesgoService(RiesgoRepository riesgoRepository, PolizaMapper mapper) {
        this.riesgoRepository = riesgoRepository;
        this.mapper = mapper;
    }

    @Transactional
    public RiesgoDTO cancelar(String riesgoId) {
        Riesgo riesgo = riesgoRepository.findById(riesgoId)
                .orElseThrow(() -> new EntityNotFoundException("Riesgo no encontrado"));

        if (riesgo.getEstado() == EstadoRiesgo.CANCELADO) {
            throw new BusinessException("El riesgo ya está cancelado");
        }

        riesgo.setEstado(EstadoRiesgo.CANCELADO);
        riesgo.setFechaCancelacion(LocalDate.now());

        return mapper.toDTO(riesgoRepository.save(riesgo));
    }
}
