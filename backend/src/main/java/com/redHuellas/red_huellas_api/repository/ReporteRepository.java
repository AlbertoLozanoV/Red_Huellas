
package com.redHuellas.red_huellas_api.repository;

import com.redHuellas.red_huellas_api.entity.Reporte;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

public interface ReporteRepository extends JpaRepository<Reporte, Integer> {

    @Modifying
    @Transactional
    @Query(value = """
        UPDATE reportes
        SET estado_reporte = :estado
        WHERE id_reporte = :id
        """, nativeQuery = true)
    int actualizarEstadoReporte(
            @Param("id") Integer id,
            @Param("estado") String estado
    );

    @Query(
        value = """
            SELECT r.*
            FROM reportes r
            LEFT JOIN animales a
                ON a.id_animal = r.id_animal
            LEFT JOIN especies e
                ON e.id_especie = a.id_especie
            LEFT JOIN ubicaciones u
                ON u.id_ubicacion = r.id_ubicacion
            WHERE
                (:estado IS NULL OR r.estado_reporte = :estado)
                AND (:condicion IS NULL OR UPPER(r.condicion) = UPPER(:condicion))
                AND (
                    :busqueda IS NULL
                    OR CAST(r.id_reporte AS CHAR) LIKE CONCAT('%', :busqueda, '%')
                    OR LOWER(COALESCE(a.nombre, '')) LIKE LOWER(CONCAT('%', :busqueda, '%'))
                    OR LOWER(COALESCE(e.nombre, '')) LIKE LOWER(CONCAT('%', :busqueda, '%'))
                    OR LOWER(COALESCE(u.municipio, '')) LIKE LOWER(CONCAT('%', :busqueda, '%'))
                    OR LOWER(COALESCE(u.colonia, '')) LIKE LOWER(CONCAT('%', :busqueda, '%'))
                )
            ORDER BY r.fecha_reporte DESC, r.id_reporte DESC
            """,
        countQuery = """
            SELECT COUNT(*)
            FROM reportes r
            LEFT JOIN animales a
                ON a.id_animal = r.id_animal
            LEFT JOIN especies e
                ON e.id_especie = a.id_especie
            LEFT JOIN ubicaciones u
                ON u.id_ubicacion = r.id_ubicacion
            WHERE
                (:estado IS NULL OR r.estado_reporte = :estado)
                AND (:condicion IS NULL OR UPPER(r.condicion) = UPPER(:condicion))
                AND (
                    :busqueda IS NULL
                    OR CAST(r.id_reporte AS CHAR) LIKE CONCAT('%', :busqueda, '%')
                    OR LOWER(COALESCE(a.nombre, '')) LIKE LOWER(CONCAT('%', :busqueda, '%'))
                    OR LOWER(COALESCE(e.nombre, '')) LIKE LOWER(CONCAT('%', :busqueda, '%'))
                    OR LOWER(COALESCE(u.municipio, '')) LIKE LOWER(CONCAT('%', :busqueda, '%'))
                    OR LOWER(COALESCE(u.colonia, '')) LIKE LOWER(CONCAT('%', :busqueda, '%'))
                )
            """,
        nativeQuery = true
    )
    Page<Reporte> buscarReportesAdmin(
            @Param("estado") String estado,
            @Param("condicion") String condicion,
            @Param("busqueda") String busqueda,
            Pageable pageable
    );
}
