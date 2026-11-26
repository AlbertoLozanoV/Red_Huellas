
package com.redHuellas.red_huellas_api.controller;

import com.redHuellas.red_huellas_api.entity.Animal;
import com.redHuellas.red_huellas_api.entity.Especie;
import com.redHuellas.red_huellas_api.entity.Reporte;
import com.redHuellas.red_huellas_api.entity.Ubicacion;

import com.redHuellas.red_huellas_api.repository.AnimalRepository;
import com.redHuellas.red_huellas_api.repository.EspecieRepository;
import com.redHuellas.red_huellas_api.repository.ReporteRepository;
import com.redHuellas.red_huellas_api.repository.UbicacionRepository;
import com.redHuellas.red_huellas_api.repository.UsuarioRepository;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.Map;
import java.util.Set;
import java.util.List;
import com.redHuellas.red_huellas_api.dto.ReporteAdminDTO;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Objects;
import java.util.stream.Collectors;
import com.redHuellas.red_huellas_api.repository.SolicitudAdopcionRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;


@CrossOrigin(origins = "https://reddehuellas.serveousercontent.com")
@RestController
public class ReporteController {



@GetMapping("/api/admin/reportes")
@Transactional(readOnly = true)
public Page<ReporteAdminDTO> obtenerReportesAdmin(
        @RequestParam(required = false) String estado,
        @RequestParam(required = false) String condicion,
        @RequestParam(required = false) String busqueda,
        @PageableDefault(size = 20) Pageable pageable) {

    // 1. Normalizar los filtros
    if (estado != null) {
        estado = estado.trim().toUpperCase();

        if (estado.isEmpty() || estado.equals("TODOS")) {
            estado = null;
        }
    }

    if (condicion != null) {
        condicion = condicion.trim().toUpperCase();

        if (condicion.isEmpty() || condicion.equals("TODAS")) {
            condicion = null;
        }
    }

    if (busqueda != null) {
        busqueda = busqueda.trim();

        if (busqueda.isEmpty()) {
            busqueda = null;
        }
    }

    // 2. Limitar la paginación a un máximo de 50 registros
    Pageable paginacion = PageRequest.of(
            pageable.getPageNumber(),
            Math.min(pageable.getPageSize(), 50)
    );

    // 3. Consultar solamente los reportes que coinciden con los filtros
    Page<Reporte> paginaReportes = reporteRepository.buscarReportesAdmin(
            estado,
            condicion,
            busqueda,
            paginacion
    );

    List<Reporte> reportes = paginaReportes.getContent();

    // 4. Reunir los IDs de ubicaciones y animales
    Set<Integer> idsUbicaciones = reportes.stream()
            .map(Reporte::getIdUbicacion)
            .filter(Objects::nonNull)
            .collect(Collectors.toSet());

    Set<Integer> idsAnimales = reportes.stream()
            .map(Reporte::getIdAnimal)
            .filter(Objects::nonNull)
            .collect(Collectors.toSet());

    // 5. Consultar ubicaciones en bloque
    Map<Integer, Ubicacion> ubicaciones = new HashMap<>();

    ubicacionRepository.findAllById(idsUbicaciones)
            .forEach(u -> ubicaciones.put(u.getIdUbicacion(), u));

    // 6. Consultar animales en bloque
    Map<Integer, Animal> animales = new HashMap<>();

    animalRepository.findAllById(idsAnimales)
            .forEach(a -> animales.put(a.getIdAnimal(), a));

    // 7. Consultar especies en bloque
    Set<Integer> idsEspecies = animales.values().stream()
            .map(Animal::getIdEspecie)
            .filter(Objects::nonNull)
            .collect(Collectors.toSet());

    Map<Integer, Especie> especies = new HashMap<>();

    especieRepository.findAllById(idsEspecies)
            .forEach(e -> especies.put(e.getIdEspecie(), e));

    // 8. Construir los DTO conservando la paginación
    return paginaReportes.map(reporte -> {

        ReporteAdminDTO dto = new ReporteAdminDTO();

        dto.setIdReporte(reporte.getIdReporte());
        dto.setIdUsuario(reporte.getIdUsuario());
        dto.setIdAnimal(reporte.getIdAnimal());

        dto.setDescripcion(reporte.getDescripcion());
        dto.setCondicion(reporte.getCondicion());
        dto.setEstadoReporte(reporte.getEstadoReporte());

        dto.setFechaReporte(reporte.getFechaReporte());
        dto.setHoraReporte(reporte.getHoraReporte());

        Ubicacion ubicacion = ubicaciones.get(reporte.getIdUbicacion());

        if (ubicacion != null) {
            dto.setEstado(ubicacion.getEstado());
            dto.setMunicipio(ubicacion.getMunicipio());
            dto.setColonia(ubicacion.getColonia());
            dto.setCalle(ubicacion.getCalle());
            dto.setReferencia(ubicacion.getReferencia());
        }

        Animal animal = animales.get(reporte.getIdAnimal());

        if (animal != null) {
            dto.setNombreAnimal(animal.getNombre());

            Especie especie = especies.get(animal.getIdEspecie());

            if (especie != null) {
                dto.setEspecie(especie.getNombre());
            }
        }

        return dto;
    });
}



@PutMapping("/api/admin/reportes/{id}/estado")
@Transactional
public ResponseEntity<?> actualizarEstadoReporte(
        @PathVariable Integer id,
        @RequestBody Map<String, String> datos) {

    // 1. Obtener y validar el estado
    String estado = datos.get("estado");

    if (estado == null || estado.trim().isEmpty()) {
        return ResponseEntity.badRequest().body(
                Map.of("mensaje", "Debes proporcionar un estado.")
        );
    }

    estado = estado.trim().toUpperCase();

    if (!ESTADOS_VALIDOS.contains(estado)) {
        return ResponseEntity.badRequest().body(
                Map.of("mensaje", "El estado proporcionado no es válido.")
        );
    }

    // 2. Verificar que exista el reporte
    if (!reporteRepository.existsById(id)) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                Map.of("mensaje", "No se encontró el reporte.")
        );
    }

    // 3. Actualizar directamente en la base de datos
    reporteRepository.actualizarEstadoReporte(id, estado);

    // 4. Respuesta
    return ResponseEntity.ok(
            Map.of(
                    "mensaje", "Estado del reporte actualizado correctamente.",
                    "idReporte", id,
                    "estadoReporte", estado
            )
    );
}


    private final ReporteRepository reporteRepository;
    private final UbicacionRepository ubicacionRepository;
    private final AnimalRepository animalRepository;
    private final EspecieRepository especieRepository;
    private final UsuarioRepository usuarioRepository;
    private final SolicitudAdopcionRepository solicitudAdopcionRepository;

    private static final Set<String> CONDICIONES_VALIDAS =
            Set.of("buena", "regular", "mala", "grave");

    private static final Set<String> ESTADOS_VALIDOS = Set.of(
        "PENDIENTE",
        "EN_REVISION",
        "ATENDIDO",
        "CERRADO",
        "RECHAZADO"
);

    public ReporteController(
        ReporteRepository reporteRepository,
        UbicacionRepository ubicacionRepository,
        AnimalRepository animalRepository,
        EspecieRepository especieRepository,
        UsuarioRepository usuarioRepository,
        SolicitudAdopcionRepository solicitudAdopcionRepository) {

        this.reporteRepository = reporteRepository;
        this.ubicacionRepository = ubicacionRepository;
        this.animalRepository = animalRepository;
        this.especieRepository = especieRepository;
        this.usuarioRepository = usuarioRepository;
        this.solicitudAdopcionRepository = solicitudAdopcionRepository;
}

@GetMapping("/api/admin/estadisticas")
@Transactional(readOnly = true)
public Map<String, Long> obtenerEstadisticasAdmin() {

    return Map.of(
            "totalAnimales", animalRepository.count(),
            "totalUsuarios", usuarioRepository.count(),
            "totalAdopciones", solicitudAdopcionRepository.count(),
            "totalReportes", reporteRepository.count()
    );
}

@GetMapping("/api/reportes")
public List<Reporte> reportes() {
    return reporteRepository.findAll();
}

    @PostMapping("/api/reportes")
    @Transactional
    public ResponseEntity<?> crearReporte(
            @RequestBody Map<String, Object> datos) {

        try {

            // 1. Validar datos obligatorios

            String tipoAnimal = obtenerObligatorio(datos, "animal");
            String descripcion = obtenerObligatorio(datos, "descripcion");
            String condicion = obtenerObligatorio(datos, "condicion");
            String estado = obtenerObligatorio(datos, "estado");
            String municipio = obtenerObligatorio(datos, "municipio");
            String fecha = obtenerObligatorio(datos, "fecha");
            String hora = obtenerObligatorio(datos, "hora");

            // 2. Validar tipo de animal

            String nombreEspecie = switch (tipoAnimal.toLowerCase()) {
                case "perro" -> "PERRO";
                case "gato" -> "GATO";
                case "ave" -> "Ave doméstica";
                case "otro" -> "OTRO";
                default -> throw new IllegalArgumentException(
                        "Tipo de animal no válido.");
            };

            Especie especie = especieRepository
                    .findByNombreIgnoreCase(nombreEspecie)
                    .orElseThrow(() -> new IllegalArgumentException(
                            "No se encontró la especie: " + nombreEspecie));

            // 3. Validar condición

            String condicionNormalizada = condicion.toLowerCase();

            if (!CONDICIONES_VALIDAS.contains(condicionNormalizada)) {
                throw new IllegalArgumentException(
                        "La condición debe ser buena, regular, mala o grave.");
            }

            // 4. Validar fecha y hora

            LocalDate fechaReporte;
            LocalTime horaReporte;

            try {
                fechaReporte = LocalDate.parse(fecha);
                horaReporte = LocalTime.parse(hora);
            } catch (DateTimeParseException e) {
                throw new IllegalArgumentException(
                        "La fecha o la hora tienen un formato incorrecto.");
            }

            // 5. Validar usuario

            Integer idUsuario = null;

            if (datos.get("idUsuario") != null) {

                try {
                    idUsuario = Integer.valueOf(
                            datos.get("idUsuario").toString());
                } catch (NumberFormatException e) {
                    throw new IllegalArgumentException(
                            "El identificador del usuario no es válido.");
                }

                if (!usuarioRepository.existsById(idUsuario)) {
                    throw new IllegalArgumentException(
                            "El usuario indicado no existe.");
                }
            }

            // 6. Crear ubicación

            Ubicacion ubicacion = new Ubicacion();

            ubicacion.setEstado(estado);
            ubicacion.setMunicipio(municipio);
            ubicacion.setColonia(obtenerOpcional(datos, "colonia"));
            ubicacion.setCalle(obtenerOpcional(datos, "calle"));
            ubicacion.setReferencia(obtenerOpcional(datos, "referencia"));

            ubicacion = ubicacionRepository.save(ubicacion);

            // 7. Crear animal

            Animal animal = new Animal();

            animal.setIdEspecie(especie.getIdEspecie());
            animal.setDescripcion(descripcion);
            animal.setCondicion(condicionNormalizada);

            animal = animalRepository.save(animal);

            // 8. Crear reporte

            Reporte reporte = new Reporte();

            reporte.setIdUsuario(idUsuario);
            reporte.setIdUbicacion(ubicacion.getIdUbicacion());
            reporte.setIdAnimal(animal.getIdAnimal());
            reporte.setDescripcion(descripcion);
            reporte.setCondicion(condicionNormalizada);
            reporte.setFechaReporte(fechaReporte);
            reporte.setHoraReporte(horaReporte);

            reporte = reporteRepository.save(reporte);

            // 9. Respuesta exitosa

            return ResponseEntity.status(HttpStatus.CREATED).body(
                    Map.of(
                            "mensaje", "Reporte creado correctamente",
                            "idReporte", reporte.getIdReporte(),
                            "idAnimal", animal.getIdAnimal(),
                            "idUbicacion", ubicacion.getIdUbicacion(),
                            "estadoReporte", "PENDIENTE"
                    )
            );

        } catch (IllegalArgumentException e) {

            return ResponseEntity.badRequest().body(
                    Map.of("mensaje", e.getMessage())
            );
        }
    }

    // Obtener campos obligatorios

    private String obtenerObligatorio(
            Map<String, Object> datos,
            String campo) {

        Object valor = datos.get(campo);

        if (valor == null || valor.toString().trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "El campo '" + campo + "' es obligatorio.");
        }

        return valor.toString().trim();
    }

    // Obtener campos opcionales

    private String obtenerOpcional(
            Map<String, Object> datos,
            String campo) {

        Object valor = datos.get(campo);

        if (valor == null || valor.toString().trim().isEmpty()) {
            return null;
        }

        return valor.toString().trim();
    }

}

