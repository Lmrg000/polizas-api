package com.seguros.polizas.mock;

import com.seguros.polizas.dto.CoreEventoRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/core-mock")
public class CoreMockController {

    private static final Logger log = LoggerFactory.getLogger(CoreMockController.class);

    @PostMapping("/evento")
    public ResponseEntity<Void> recibirEvento(@RequestBody CoreEventoRequest request) {
        log.info("[CORE-MOCK] Evento recibido: {} | Póliza ID: {}",
                request.evento(), request.polizaId());
        return ResponseEntity.ok().build();
    }
}
