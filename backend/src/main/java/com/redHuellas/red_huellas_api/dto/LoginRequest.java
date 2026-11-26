package com.redHuellas.red_huellas_api.dto;

public record LoginRequest(
    String correo,
    String password
) {}