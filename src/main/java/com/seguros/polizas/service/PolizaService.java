package com.seguros.polizas.service;

import com.seguros.polizas.client.CoreMockClient;
import com.seguros.polizas.dto.PolizaDTO;
import com.seguros.polizas.dto.RenovarRequest;
import com.seguros.polizas.dto.RiesgoDTO;
import com.seguros.polizas.enums.EstadoPoliza;
import com.seguros.polizas.enums.EstadoRiesgo;
import com.seguros.polizas.enums.TipoPoliza;
import com.seguros.polizas.exception.BusinessException;
import com.seguros.polizas.mapper.PolizaMapper;
import com.seguros.polizas.model.Poliza;
import com.seguros.polizas.model.Riesgo;
import com.seguros.polizas.repository.PolizaRepository;
import com.seguros.polizas.repository.RiesgoRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class PolizaService {

    private final PolizaRepository polizaRepository;
    private final RiesgoRepository riesgoRepository;
    private final PolizaMapper mapper;
    private final CoreMockClient coreMockClient;

    public PolizaService(PolizaRepository polizaRepository,
                         RiesgoRepository riesgoRepository,
                         PolizaMapper mapper,
                         CoreMockClient coreMockClient) {
        this.polizaRepository = polizaRepository;
        this.riesgoRepository = riesgoRepository;
        this.mapper = mapper;
        this.coreMockClient = coreMockClient;
    }

    public List<PolizaDTO> listar(TipoPoliza tipo, EstadoPoliza estado) {
        List<Poliza> polizas;
        if (tipo != null && estado != null) {
            polizas = polizaRepository.findByTipoAndEstado(tipo, estado);
        } else if (tipo != null) {
            polizas = polizaRepository.findByTipo(tipo);
        } else if (estado != null) {
            polizas = polizaRepository.findByEstado(estado);
        } else {
            polizas = polizaRepository.findAll();
        }
        return polizas.stream().map(mapper::toDTO).toList();
    }

    public List<RiesgoDTO> getRiesgos(String polizaId) {
        Poliza poliza = findPolizaOrThrow(polizaId);
        return poliza.getRiesgos().stream().map(mapper::toDTO).toList();
    }

    @Transactional
    public PolizaDTO renovar(String polizaId, RenovarRequest request) {
        Poliza poliza = findPolizaOrThrow(polizaId);

        if (poliza.getEstado() == EstadoPoliza.CANCELADA) {
            throw new BusinessException("No se puede renovar una póliza cancelada");
        }

        BigDecimal ipc = request.getIpc();
        BigDecimal factor = BigDecimal.ONE.add(
                ipc.divide(BigDecimal.valueOf(100), 6, RoundingMode.HALF_UP));

        poliza.setCanonMensual(poliza.getCanonMensual().multiply(factor).setScale(2, RoundingMode.HALF_UP));

        long meses = ChronoUnit.MONTHS.between(poliza.getFechaInicio(), poliza.getFechaFin());
        if (meses <= 0) {
            meses = 12;
        }
        poliza.setPrimaTotal(poliza.getCanonMensual().multiply(BigDecimal.valueOf(meses)).setScale(2, RoundingMode.HALF_UP));
        poliza.setEstado(EstadoPoliza.RENOVADA);

        Poliza guardada = polizaRepository.save(poliza);
        coreMockClient.enviarEvento("ACTUALIZACION", polizaId);

        return mapper.toDTO(guardada);
    }

    @Transactional
    public PolizaDTO cancelar(String polizaId) {
        Poliza poliza = findPolizaOrThrow(polizaId);

        poliza.setEstado(EstadoPoliza.CANCELADA);
        poliza.getRiesgos().forEach(riesgo -> {
            riesgo.setEstado(EstadoRiesgo.CANCELADO);
            if (riesgo.getFechaCancelacion() == null) {
                riesgo.setFechaCancelacion(LocalDate.now());
            }
        });

        Poliza guardada = polizaRepository.save(poliza);
        coreMockClient.enviarEvento("CANCELACION", polizaId);

        return mapper.toDTO(guardada);
    }

    @Transactional
    public RiesgoDTO agregarRiesgo(String polizaId, RiesgoDTO dto) {
        Poliza poliza = findPolizaOrThrow(polizaId);

        if (poliza.getTipo() != TipoPoliza.COLECTIVA) {
            throw new BusinessException("Solo pólizas COLECTIVAS pueden tener múltiples riesgos");
        }

        long activos = poliza.getRiesgos().stream()
                .filter(r -> r.getEstado() == EstadoRiesgo.ACTIVO)
                .count();
        if (poliza.getTipo() == TipoPoliza.INDIVIDUAL && activos >= 1) {
            throw new BusinessException("Una póliza individual solo puede tener 1 riesgo");
        }

        Riesgo riesgo = mapper.toEntity(dto);
        riesgo.setPoliza(poliza);
        riesgo.setEstado(EstadoRiesgo.ACTIVO);
        if (riesgo.getFechaInclusion() == null) {
            riesgo.setFechaInclusion(LocalDate.now());
        }

        poliza.getRiesgos().add(riesgo);
        Riesgo guardado = riesgoRepository.save(riesgo);

        return mapper.toDTO(guardado);
    }

    private Poliza findPolizaOrThrow(String polizaId) {
        return polizaRepository.findById(polizaId)
                .orElseThrow(() -> new EntityNotFoundException("Póliza no encontrada"));
    }
}
