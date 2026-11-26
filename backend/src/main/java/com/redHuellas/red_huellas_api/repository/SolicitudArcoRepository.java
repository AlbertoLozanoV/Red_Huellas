
package com.redHuellas.red_huellas_api.repository;

import com.redHuellas.red_huellas_api.entity.SolicitudArco;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface SolicitudArcoRepository
        extends JpaRepository<SolicitudArco, Integer> {

    List<SolicitudArco> findByIdUsuario(Integer idUsuario);

    List<SolicitudArco> findByEstado(String estado);

    @Query(
        value = """
            SELECT s.*
            FROM solicitudes_arco s
            WHERE
                (:estado IS NULL OR UPPER(s.estado) = UPPER(:estado))
                AND (
                    :busqueda IS NULL
                    OR CAST(s.id_solicitud_arco AS CHAR)
                        LIKE CONCAT('%', :busqueda, '%')
                    OR CAST(s.id_usuario AS CHAR)
                        LIKE CONCAT('%', :busqueda, '%')
                    OR LOWER(COALESCE(s.derecho, ''))
                        LIKE LOWER(CONCAT('%', :busqueda, '%'))
                    OR LOWER(COALESCE(s.descripcion, ''))
                        LIKE LOWER(CONCAT('%', :busqueda, '%'))
                ) AND (:derecho IS NULL OR UPPER(s.derecho) = UPPER(:derecho))
            ORDER BY s.fecha_solicitud DESC, s.id_solicitud_arco DESC
            """,
        countQuery = """
            SELECT COUNT(*)
            FROM solicitudes_arco s
            WHERE
                (:estado IS NULL OR UPPER(s.estado) = UPPER(:estado))
                AND (
                    :busqueda IS NULL
                    OR CAST(s.id_solicitud_arco AS CHAR)
                        LIKE CONCAT('%', :busqueda, '%')
                    OR CAST(s.id_usuario AS CHAR)
                        LIKE CONCAT('%', :busqueda, '%')
                    OR LOWER(COALESCE(s.derecho, ''))
                        LIKE LOWER(CONCAT('%', :busqueda, '%'))
                    OR LOWER(COALESCE(s.descripcion, ''))
                        LIKE LOWER(CONCAT('%', :busqueda, '%'))
                ) AND (:derecho IS NULL OR UPPER(s.derecho) = UPPER(:derecho))
            """,
        nativeQuery = true
    )
Page<SolicitudArco> buscarSolicitudesAdmin(
        @Param("estado") String estado,
        @Param("derecho") String derecho,
        @Param("busqueda") String busqueda,
        Pageable pageable
);
}
