
package com.redHuellas.red_huellas_api.projection;

import java.time.LocalDateTime;

public interface SolicitudAdopcionAdminProjection {

    Integer getIdSolicitud();
    Integer getIdUsuario();
    Integer getIdAnimal();

    String getDireccion();
    Boolean getTieneAnimales();
    String getTipoAnimales();
    String getMotivo();
    Boolean getPuedeCubrirGastos();

    String getEstadoSolicitud();
    LocalDateTime getFechaSolicitud();
    LocalDateTime getFechaActualizacion();

    String getNombreAnimal();
    String getNombreUsuario();
}
