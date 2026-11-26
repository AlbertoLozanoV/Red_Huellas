
package com.redHuellas.red_huellas_api.dto;

public record RegistroResponse(
    Integer idUsuario,
    Integer idPersona,
    String nombre,
    String apellido,
    String correo,
    String mensaje
) {}
