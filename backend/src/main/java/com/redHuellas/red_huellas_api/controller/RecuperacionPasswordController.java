
package com.redHuellas.red_huellas_api.controller;

import com.redHuellas.red_huellas_api.service.RecuperacionPasswordService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/recuperacion-password")
@CrossOrigin(origins = "https://reddehuellas.serveousercontent.com")
public class RecuperacionPasswordController {

    private final RecuperacionPasswordService recuperacionService;

    public RecuperacionPasswordController(
            RecuperacionPasswordService recuperacionService) {
        this.recuperacionService = recuperacionService;
    }

    @PostMapping("/solicitar")
    public ResponseEntity<Map<String, String>> solicitarRecuperacion(
            @RequestBody Map<String, String> datos) {

        String correo = datos.get("correo");

        if (correo == null || correo.isBlank()) {
            return ResponseEntity.badRequest().body(
                    Map.of("mensaje", "Debes proporcionar un correo electrónico.")
            );
        }

        recuperacionService.solicitarRecuperacion(correo);

        return ResponseEntity.ok(
                Map.of(
                        "mensaje",
                        "Si existe una cuenta asociada a ese correo, recibirás instrucciones para recuperar tu contraseña."
                )
        );
    }

    @PostMapping("/restablecer")
public ResponseEntity<Map<String, String>> restablecerPassword(
        @RequestBody Map<String, String> datos) {

    String token = datos.get("token");
    String nuevaPassword = datos.get("nuevaPassword");

    try {
        recuperacionService.restablecerPassword(token, nuevaPassword);

        return ResponseEntity.ok(Map.of(
            "mensaje", "Tu contraseña se ha restablecido correctamente."
        ));

    } catch (IllegalArgumentException e) {

        return ResponseEntity.badRequest().body(Map.of(
            "mensaje", e.getMessage()
        ));
    }
}
}
