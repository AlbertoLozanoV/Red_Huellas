package com.redHuellas.red_huellas_api.controller;

import com.redHuellas.red_huellas_api.dto.LoginRequest;
import com.redHuellas.red_huellas_api.dto.LoginResponse;
import com.redHuellas.red_huellas_api.service.LoginService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/login")
@CrossOrigin(origins = "https://reddehuellas.serveousercontent.com")
public class LoginController {

    private final LoginService loginService;

    public LoginController(LoginService loginService) {
        this.loginService = loginService;
    }

    @PostMapping
    public ResponseEntity<LoginResponse> iniciarSesion(
            @RequestBody LoginRequest datos) {

        LoginResponse respuesta = loginService.iniciarSesion(datos);

        return ResponseEntity.ok(respuesta);
    }
}