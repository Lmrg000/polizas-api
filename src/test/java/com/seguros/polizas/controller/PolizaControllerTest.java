package com.seguros.polizas.controller;

import com.seguros.polizas.dto.PolizaDTO;
import com.seguros.polizas.enums.EstadoPoliza;
import com.seguros.polizas.enums.TipoPoliza;
import com.seguros.polizas.security.ApiKeyFilter;
import com.seguros.polizas.service.PolizaService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PolizaController.class)
@Import(ApiKeyFilter.class)
class PolizaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PolizaService polizaService;

    @Test
    void listar_sinApiKey_retorna401() throws Exception {
        mockMvc.perform(get("/api/v1/polizas"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void listar_conFiltros_retorna200() throws Exception {
        PolizaDTO dto = new PolizaDTO();
        dto.setId("pol-1");
        dto.setTipo(TipoPoliza.INDIVIDUAL);
        dto.setEstado(EstadoPoliza.ACTIVA);

        when(polizaService.listar(eq(TipoPoliza.INDIVIDUAL), eq(EstadoPoliza.ACTIVA)))
                .thenReturn(List.of(dto));

        mockMvc.perform(get("/api/v1/polizas")
                        .param("tipo", "INDIVIDUAL")
                        .param("estado", "ACTIVA")
                        .header("x-api-key", "123456")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value("pol-1"));
    }
}
