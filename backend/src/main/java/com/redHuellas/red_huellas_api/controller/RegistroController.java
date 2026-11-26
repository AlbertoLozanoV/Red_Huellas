
package com.redHuellas.red_huellas_api.controller;

import com.redHuellas.red_huellas_api.dto.RegistroRequest;
import com.redHuellas.red_huellas_api.dto.RegistroResponse;
import com.redHuellas.red_huellas_api.service.RegistroService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/registro")
@CrossOrigin(origins = "https://reddehuellas.serveousercontent.com")
public class RegistroController {

    private final RegistroService registroService;

    public RegistroController(RegistroService registroService) {
        this.registroService = registroService;
    }

    @PostMapping
    public ResponseEntity<RegistroResponse> registrar(
            @RequestBody RegistroRequest datos) {

        RegistroResponse respuesta = registroService.registrar(datos);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(respuesta);
    }
}
