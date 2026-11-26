
package com.redHuellas.red_huellas_api.service;

import com.redHuellas.red_huellas_api.entity.SolicitudArco;
import com.redHuellas.red_huellas_api.repository.SolicitudArcoRepository;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;

import java.util.List;
import java.util.Set;

@Service
public class SolicitudArcoService {

    private final SolicitudArcoRepository solicitudArcoRepository;

    private static final Set<String> DERECHOS_VALIDOS = Set.of(
            "ACCESO",
            "RECTIFICACION",
            "CANCELACION",
            "OPOSICION"
    );

    public SolicitudArcoService(
            SolicitudArcoRepository solicitudArcoRepository) {
        this.solicitudArcoRepository = solicitudArcoRepository;
    }

    public SolicitudArco crearSolicitud(SolicitudArco solicitud) {
        if (solicitud.getIdUsuario() == null) {
            throw new IllegalArgumentException(
                    "El ID del usuario es obligatorio.");
        }

        if (solicitud.getDerecho() == null ||
                !DERECHOS_VALIDOS.contains(
                        solicitud.getDerecho().trim().toUpperCase())) {
            throw new IllegalArgumentException(
                    "El derecho debe ser ACCESO, RECTIFICACION, "
                    + "CANCELACION u OPOSICION.");
        }

        if (solicitud.getDescripcion() == null ||
                solicitud.getDescripcion().trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "La descripción es obligatoria.");
        }

        solicitud.setDerecho(
                solicitud.getDerecho().trim().toUpperCase());
        solicitud.setDescripcion(
                solicitud.getDescripcion().trim());
        solicitud.setEstado("PENDIENTE");
        solicitud.setRespuesta(null);
        solicitud.setFechaRespuesta(null);

        return solicitudArcoRepository.save(solicitud);
    }

    public List<SolicitudArco> obtenerPorUsuario(Integer idUsuario) {
        return solicitudArcoRepository.findByIdUsuario(idUsuario);
    }

    public List<SolicitudArco> obtenerTodas() {
        return solicitudArcoRepository.findAll();
    }

    public List<SolicitudArco> obtenerPorEstado(String estado) {
        return solicitudArcoRepository.findByEstado(
                estado.trim().toUpperCase());
    }

    
public SolicitudArco actualizarSolicitud(
        Integer idSolicitudArco,
        SolicitudArco datos) {

    SolicitudArco existente = solicitudArcoRepository
            .findById(idSolicitudArco)
            .orElseThrow(() -> new IllegalArgumentException(
                    "No existe la solicitud ARCO con ID "
                    + idSolicitudArco));

    if (!"PENDIENTE".equals(existente.getEstado())) {
        throw new IllegalArgumentException(
                "Solo se pueden modificar solicitudes pendientes.");
    }

    if (datos.getDerecho() == null ||
            !DERECHOS_VALIDOS.contains(
                    datos.getDerecho().trim().toUpperCase())) {
        throw new IllegalArgumentException(
                "El derecho debe ser ACCESO, RECTIFICACION, "
                + "CANCELACION u OPOSICION.");
    }

    if (datos.getDescripcion() == null ||
            datos.getDescripcion().trim().isEmpty()) {
        throw new IllegalArgumentException(
                "La descripción es obligatoria.");
    }

    existente.setDerecho(datos.getDerecho().trim().toUpperCase());
    existente.setDescripcion(datos.getDescripcion().trim());

    return solicitudArcoRepository.save(existente);
}


public void eliminarSolicitud(Integer idSolicitudArco) {
    SolicitudArco existente = solicitudArcoRepository
            .findById(idSolicitudArco)
            .orElseThrow(() -> new IllegalArgumentException(
                    "No existe la solicitud ARCO con ID "
                    + idSolicitudArco));

    if (!"PENDIENTE".equals(existente.getEstado())) {
        throw new IllegalArgumentException(
                "Solo se pueden eliminar solicitudes pendientes.");
    }

    solicitudArcoRepository.delete(existente);
}

public SolicitudArco responderSolicitud(
        Integer idSolicitudArco,
        String estado,
        String respuesta) {

    SolicitudArco existente = solicitudArcoRepository
            .findById(idSolicitudArco)
            .orElseThrow(() -> new IllegalArgumentException(
                    "No existe la solicitud ARCO con ID "
                    + idSolicitudArco));

    Set<String> ESTADOS_VALIDOS = Set.of(
            "PENDIENTE",
            "EN_REVISION",
            "ATENDIDA",
            "RECHAZADA"
    );

    if (estado == null ||
            !ESTADOS_VALIDOS.contains(estado.trim().toUpperCase())) {
        throw new IllegalArgumentException(
                "El estado debe ser PENDIENTE, EN_REVISION, ATENDIDA o RECHAZADA.");
    }

    String estadoNormalizado = estado.trim().toUpperCase();

    if (("ATENDIDA".equals(estadoNormalizado)
            || "RECHAZADA".equals(estadoNormalizado))
            && (respuesta == null || respuesta.trim().isEmpty())) {
        throw new IllegalArgumentException(
                "Debes proporcionar una respuesta para cerrar la solicitud.");
    }

    existente.setEstado(estadoNormalizado);

    if ("ATENDIDA".equals(estadoNormalizado)
            || "RECHAZADA".equals(estadoNormalizado)) {
        existente.setRespuesta(respuesta.trim());
        existente.setFechaRespuesta(LocalDateTime.now());
    } else {
        existente.setRespuesta(null);
        existente.setFechaRespuesta(null);
    }

    return solicitudArcoRepository.save(existente);
}

}
