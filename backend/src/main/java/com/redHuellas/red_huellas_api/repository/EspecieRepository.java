
package com.redHuellas.red_huellas_api.repository;

import com.redHuellas.red_huellas_api.entity.Especie;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface EspecieRepository extends JpaRepository<Especie, Integer> {

    Optional<Especie> findByNombreIgnoreCase(String nombre);
}

