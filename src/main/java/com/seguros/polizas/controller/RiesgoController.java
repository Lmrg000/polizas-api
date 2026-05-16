package com.seguros.polizas.controller;

import com.seguros.polizas.dto.RiesgoDTO;
import com.seguros.polizas.service.RiesgoService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/riesgos")
public class RiesgoController {

    private final RiesgoService riesgoService;

    public RiesgoController(RiesgoService riesgoService) {
        this.riesgoService = riesgoService;
    }

    @PostMapping("/{id}/cancelar")
    public ResponseEntity<RiesgoDTO> cancelar(@PathVariable String id) {
        return ResponseEntity.ok(riesgoService.cancelar(id));
    }
}
