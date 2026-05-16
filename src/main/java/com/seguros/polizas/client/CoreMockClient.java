package com.seguros.polizas.client;

import com.seguros.polizas.dto.CoreEventoRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class CoreMockClient {

    private static final Logger log = LoggerFactory.getLogger(CoreMockClient.class);

    private final RestClient restClient;

    public CoreMockClient(@Value("${core-mock.base-url:http://localhost:8080}") String baseUrl) {
        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .build();
    }

    public void enviarEvento(String evento, String polizaId) {
        try {
            restClient.post()
                    .uri("/core-mock/evento")
                    .contentType(MediaType.APPLICATION_JSON)
                    .header("x-api-key", "123456")
                    .body(new CoreEventoRequest(evento, polizaId))
                    .retrieve()
                    .toBodilessEntity();
        } catch (Exception ex) {
            log.warn("No se pudo notificar al CORE mock para póliza {}: {}", polizaId, ex.getMessage());
        }
    }
}
