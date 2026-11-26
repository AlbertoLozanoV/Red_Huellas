package com.redHuellas.red_huellas_api.dto;

public record RegistroRequest(
    String nombre,
    String apellido,
    String correo,
    String password
) {}
