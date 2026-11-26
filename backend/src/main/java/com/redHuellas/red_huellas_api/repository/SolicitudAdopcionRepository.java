
package com.redHuellas.red_huellas_api.repository;

import com.redHuellas.red_huellas_api.entity.SolicitudAdopcion;
import com.redHuellas.red_huellas_api.projection.SolicitudAdopcionAdminProjection;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Query;

public interface SolicitudAdopcionRepository
        extends JpaRepository<SolicitudAdopcion, Integer> {

    @Query(
        value = """
            SELECT
                s.id_solicitud AS idSolicitud,
                s.id_usuario AS idUsuario,
                s.id_animal AS idAnimal,
                s.direccion AS direccion,
                s.tiene_animales AS tieneAnimales,
                s.tipo_animales AS tipoAnimales,
                s.motivo AS motivo,
                s.puede_cubrir_gastos AS puedeCubrirGastos,
                s.estado_solicitud AS estadoSolicitud,
                s.fecha_solicitud AS fechaSolicitud,
                s.fecha_actualizacion AS fechaActualizacion,

                a.nombre AS nombreAnimal,

                CONCAT(
                    COALESCE(p.nombre, ''),
                    ' ',
                    COALESCE(p.apellido, '')
                ) AS nombreUsuario

            FROM solicitudes_adopcion s

            LEFT JOIN animales a
                ON a.id_animal = s.id_animal

            LEFT JOIN usuarios u
                ON u.id_usuario = s.id_usuario

            LEFT JOIN personas p
                ON p.id_persona = u.id_persona

            WHERE
                (:estado IS NULL
                    OR UPPER(s.estado_solicitud) = UPPER(:estado))

                AND (
                    :busqueda IS NULL

                    OR CAST(s.id_solicitud AS CHAR)
                        LIKE CONCAT('%', :busqueda, '%')

                    OR LOWER(COALESCE(a.nombre, ''))
                        LIKE LOWER(CONCAT('%', :busqueda, '%'))

                    OR LOWER(
                        CONCAT(
                            COALESCE(p.nombre, ''),
                            ' ',
                            COALESCE(p.apellido, '')
                        )
                    ) LIKE LOWER(CONCAT('%', :busqueda, '%'))
                )

            ORDER BY
                s.fecha_solicitud DESC,
                s.id_solicitud DESC
            """,

        countQuery = """
            SELECT COUNT(*)

            FROM solicitudes_adopcion s

            LEFT JOIN animales a
                ON a.id_animal = s.id_animal

            LEFT JOIN usuarios u
                ON u.id_usuario = s.id_usuario

            LEFT JOIN personas p
                ON p.id_persona = u.id_persona

            WHERE
                (:estado IS NULL
                    OR UPPER(s.estado_solicitud) = UPPER(:estado))

                AND (
                    :busqueda IS NULL

                    OR CAST(s.id_solicitud AS CHAR)
                        LIKE CONCAT('%', :busqueda, '%')

                    OR LOWER(COALESCE(a.nombre, ''))
                        LIKE LOWER(CONCAT('%', :busqueda, '%'))

                    OR LOWER(
                        CONCAT(
                            COALESCE(p.nombre, ''),
                            ' ',
                            COALESCE(p.apellido, '')
                        )
                    ) LIKE LOWER(CONCAT('%', :busqueda, '%'))
                )
            """,

        nativeQuery = true
    )
    Page<SolicitudAdopcionAdminProjection> buscarSolicitudesAdmin(
        @Param("estado") String estado,
        @Param("busqueda") String busqueda,
        Pageable pageable
    );
}
