package com.seguros.polizas.controller;

import com.seguros.polizas.dto.PolizaDTO;
import com.seguros.polizas.dto.RenovarRequest;
import com.seguros.polizas.dto.RiesgoDTO;
import com.seguros.polizas.enums.EstadoPoliza;
import com.seguros.polizas.enums.TipoPoliza;
import com.seguros.polizas.service.PolizaService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/polizas")
public class PolizaController {

    private final PolizaService polizaService;

    public PolizaController(PolizaService polizaService) {
        this.polizaService = polizaService;
    }

    @GetMapping
    public ResponseEntity<List<PolizaDTO>> listar(
            @RequestParam(required = false) TipoPoliza tipo,
            @RequestParam(required = false) EstadoPoliza estado) {
        return ResponseEntity.ok(polizaService.listar(tipo, estado));
    }

    @GetMapping("/{id}/riesgos")
    public ResponseEntity<List<RiesgoDTO>> getRiesgos(@PathVariable String id) {
        return ResponseEntity.ok(polizaService.getRiesgos(id));
    }

    @PostMapping("/{id}/renovar")
    public ResponseEntity<PolizaDTO> renovar(
            @PathVariable String id,
            @Valid @RequestBody RenovarRequest request) {
        return ResponseEntity.ok(polizaService.renovar(id, request));
    }

    @PostMapping("/{id}/cancelar")
    public ResponseEntity<PolizaDTO> cancelar(@PathVariable String id) {
        return ResponseEntity.ok(polizaService.cancelar(id));
    }

    @PostMapping("/{id}/riesgos")
    public ResponseEntity<RiesgoDTO> agregarRiesgo(
            @PathVariable String id,
            @Valid @RequestBody RiesgoDTO dto) {
        return ResponseEntity.ok(polizaService.agregarRiesgo(id, dto));
    }
}
