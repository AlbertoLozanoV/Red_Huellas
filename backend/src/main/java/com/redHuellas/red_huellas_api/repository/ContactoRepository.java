
package com.redHuellas.red_huellas_api.repository;

import com.redHuellas.red_huellas_api.entity.Contacto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ContactoRepository extends JpaRepository<Contacto, Integer> {

    Optional<Contacto> findByCorreoIgnoreCase(String correo);

    boolean existsByCorreoIgnoreCase(String correo);
}
