package com.redHuellas.red_huellas_api.dto;

public record LoginResponse(
    Integer idUsuario,
    Integer idPersona,
    Integer idRol,
    String nombre,
    String apellido,
    String correo,
    String mensaje
) {}