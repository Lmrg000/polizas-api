package com.seguros.polizas.service;

import com.seguros.polizas.client.CoreMockClient;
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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PolizaServiceTest {

    @Mock
    private PolizaRepository polizaRepository;

    @Mock
    private RiesgoRepository riesgoRepository;

    @Mock
    private PolizaMapper mapper;

    @Mock
    private CoreMockClient coreMockClient;

    @InjectMocks
    private PolizaService polizaService;

    private Poliza polizaActiva;

    @BeforeEach
    void setUp() {
        polizaActiva = new Poliza();
        polizaActiva.setId("pol-1");
        polizaActiva.setTipo(TipoPoliza.COLECTIVA);
        polizaActiva.setEstado(EstadoPoliza.ACTIVA);
        polizaActiva.setCanonMensual(new BigDecimal("1000000"));
        polizaActiva.setPrimaTotal(new BigDecimal("12000000"));
        polizaActiva.setFechaInicio(LocalDate.of(2024, 1, 1));
        polizaActiva.setFechaFin(LocalDate.of(2024, 12, 31));
        polizaActiva.setRiesgos(new ArrayList<>());
    }

    @Test
    void renovar_incrementaCanonYEstadoRenovada() {
        when(polizaRepository.findById("pol-1")).thenReturn(Optional.of(polizaActiva));
        when(polizaRepository.save(any(Poliza.class))).thenAnswer(inv -> inv.getArgument(0));
        when(mapper.toDTO(any(Poliza.class))).thenReturn(new com.seguros.polizas.dto.PolizaDTO());

        RenovarRequest request = new RenovarRequest();
        request.setIpc(new BigDecimal("5"));

        polizaService.renovar("pol-1", request);

        assertEquals(EstadoPoliza.RENOVADA, polizaActiva.getEstado());
        assertEquals(new BigDecimal("1050000.00"), polizaActiva.getCanonMensual());
        verify(coreMockClient).enviarEvento("ACTUALIZACION", "pol-1");
    }

    @Test
    void renovar_polizaCancelada_lanzaBusinessException() {
        polizaActiva.setEstado(EstadoPoliza.CANCELADA);
        when(polizaRepository.findById("pol-1")).thenReturn(Optional.of(polizaActiva));

        RenovarRequest request = new RenovarRequest();
        request.setIpc(new BigDecimal("3"));

        assertThrows(BusinessException.class, () -> polizaService.renovar("pol-1", request));
    }

    @Test
    void cancelar_cancelaRiesgosEnCascada() {
        Riesgo riesgo = new Riesgo();
        riesgo.setEstado(EstadoRiesgo.ACTIVO);
        polizaActiva.getRiesgos().add(riesgo);

        when(polizaRepository.findById("pol-1")).thenReturn(Optional.of(polizaActiva));
        when(polizaRepository.save(any(Poliza.class))).thenAnswer(inv -> inv.getArgument(0));
        when(mapper.toDTO(any(Poliza.class))).thenReturn(new com.seguros.polizas.dto.PolizaDTO());

        polizaService.cancelar("pol-1");

        assertEquals(EstadoPoliza.CANCELADA, polizaActiva.getEstado());
        assertEquals(EstadoRiesgo.CANCELADO, riesgo.getEstado());
        verify(coreMockClient).enviarEvento("CANCELACION", "pol-1");
    }

    @Test
    void agregarRiesgo_individual_lanzaBusinessException() {
        polizaActiva.setTipo(TipoPoliza.INDIVIDUAL);
        when(polizaRepository.findById("pol-1")).thenReturn(Optional.of(polizaActiva));

        RiesgoDTO dto = new RiesgoDTO();
        dto.setDescripcion("Nuevo riesgo");

        assertThrows(BusinessException.class, () -> polizaService.agregarRiesgo("pol-1", dto));
    }
}
