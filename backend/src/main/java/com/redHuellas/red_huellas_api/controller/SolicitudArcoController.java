
package com.redHuellas.red_huellas_api.controller;

import com.redHuellas.red_huellas_api.entity.SolicitudArco;
import com.redHuellas.red_huellas_api.service.SolicitudArcoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import com.redHuellas.red_huellas_api.repository.SolicitudArcoRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;

@CrossOrigin(origins = "https://reddehuellas.serveousercontent.com")
@RestController
@RequestMapping("/api/solicitudes-arco")
public class SolicitudArcoController {

    private final SolicitudArcoService solicitudArcoService;
    private final SolicitudArcoRepository solicitudArcoRepository;
    

public SolicitudArcoController(
        SolicitudArcoService solicitudArcoService,
        SolicitudArcoRepository solicitudArcoRepository) {

    this.solicitudArcoService = solicitudArcoService;
    this.solicitudArcoRepository = solicitudArcoRepository;
}

    @PostMapping
    public ResponseEntity<SolicitudArco> crearSolicitud(
            @RequestBody SolicitudArco solicitud) {

        SolicitudArco creada =
                solicitudArcoService.crearSolicitud(solicitud);

        return ResponseEntity.status(HttpStatus.CREATED).body(creada);
    }

    @GetMapping("/usuario/{idUsuario}")
    public ResponseEntity<List<SolicitudArco>> obtenerPorUsuario(
            @PathVariable Integer idUsuario) {

        return ResponseEntity.ok(
                solicitudArcoService.obtenerPorUsuario(idUsuario));
    }

    @GetMapping
    public ResponseEntity<List<SolicitudArco>> obtenerTodas() {
        return ResponseEntity.ok(
                solicitudArcoService.obtenerTodas());
    }

    @GetMapping("/estado/{estado}")
    public ResponseEntity<List<SolicitudArco>> obtenerPorEstado(
            @PathVariable String estado) {

        return ResponseEntity.ok(
                solicitudArcoService.obtenerPorEstado(estado));
    }

    
@PutMapping("/{id}")
public ResponseEntity<SolicitudArco> actualizarSolicitud(
        @PathVariable Integer id,
        @RequestBody SolicitudArco solicitud) {

    SolicitudArco actualizada =
            solicitudArcoService.actualizarSolicitud(id, solicitud);

    return ResponseEntity.ok(actualizada);
}

@GetMapping("/admin")
public ResponseEntity<Page<SolicitudArco>> obtenerSolicitudesAdmin(
        @RequestParam(required = false) String estado,
        @RequestParam(required = false) String derecho,
        @RequestParam(required = false) String busqueda,
        @PageableDefault(size = 20) Pageable pageable) {

    if (estado != null) {
        estado = estado.trim().toUpperCase();

        if (estado.isEmpty() || estado.equals("TODOS")) {
            estado = null;
        }
    }

    if (busqueda != null) {
        busqueda = busqueda.trim();

        if (busqueda.isEmpty()) {
            busqueda = null;
        }
    }

    Pageable paginacion = PageRequest.of(
            pageable.getPageNumber(),
            Math.min(pageable.getPageSize(), 50)
    );
    if (derecho != null) {
    derecho = derecho.trim().toUpperCase();

    if (derecho.isEmpty() || derecho.equals("TODOS")) {
        derecho = null;
    }
}

Page<SolicitudArco> solicitudes =
        solicitudArcoRepository.buscarSolicitudesAdmin(
                estado,
                derecho,
                busqueda,
                paginacion
        );

    return ResponseEntity.ok(solicitudes);
}

@DeleteMapping("/{idSolicitudArco}")
public ResponseEntity<Void> eliminarSolicitud(
        @PathVariable Integer idSolicitudArco) {

    solicitudArcoService.eliminarSolicitud(idSolicitudArco);

    return ResponseEntity.noContent().build();
}


    @PutMapping("/admin/{id}/responder")
public ResponseEntity<SolicitudArco> responderSolicitud(
        @PathVariable Integer id,
        @RequestBody SolicitudArco solicitud) {

    SolicitudArco actualizada = solicitudArcoService.responderSolicitud(
            id,
            solicitud.getEstado(),
            solicitud.getRespuesta()
    );

    return ResponseEntity.ok(actualizada);
}
}


