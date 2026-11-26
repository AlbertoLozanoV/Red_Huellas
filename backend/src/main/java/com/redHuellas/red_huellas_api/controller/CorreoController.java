package com.redHuellas.red_huellas_api.controller;

import com.redHuellas.red_huellas_api.service.CorreoService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/correo")
public class CorreoController {

    private final CorreoService correoService;

    public CorreoController(CorreoService correoService) {
        this.correoService = correoService;
    }

    @PostMapping("/prueba")
    public ResponseEntity<Map<String, String>> enviarCorreoPrueba(
            @RequestBody Map<String, String> datos) {

        String destinatario = datos.get("correo");

        if (destinatario == null || destinatario.isBlank()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("mensaje", "Debes proporcionar un correo."));
        }

        correoService.enviarCorreoPrueba(destinatario);

        return ResponseEntity.ok(
                Map.of("mensaje", "Correo enviado correctamente.")
        );
    }
}