
package com.redHuellas.red_huellas_api.repository;

import com.redHuellas.red_huellas_api.entity.Animal;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AnimalRepository extends JpaRepository<Animal, Integer> {

    @Query(
        value = """
            SELECT a.*
            FROM animales a
            WHERE
                (:especie IS NULL OR a.id_especie = :especie)
                AND (
                    :condicion IS NULL
                    OR UPPER(a.condicion) = UPPER(:condicion)
                )
                AND (
                    :busqueda IS NULL
                    OR LOWER(COALESCE(a.nombre, ''))
                        LIKE LOWER(CONCAT('%', :busqueda, '%'))
                )
            ORDER BY a.fecha_registro DESC, a.id_animal DESC
            """,
        countQuery = """
            SELECT COUNT(*)
            FROM animales a
            WHERE
                (:especie IS NULL OR a.id_especie = :especie)
                AND (
                    :condicion IS NULL
                    OR UPPER(a.condicion) = UPPER(:condicion)
                )
                AND (
                    :busqueda IS NULL
                    OR LOWER(COALESCE(a.nombre, ''))
                        LIKE LOWER(CONCAT('%', :busqueda, '%'))
                )
            """,
        nativeQuery = true
    )
    Page<Animal> buscarAnimalesAdmin(
        @Param("especie") Integer especie,
        @Param("condicion") String condicion,
        @Param("busqueda") String busqueda,
        Pageable pageable
    );
}
