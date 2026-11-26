
package com.redHuellas.red_huellas_api.repository;

import com.redHuellas.red_huellas_api.entity.Raza;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RazaRepository extends JpaRepository<Raza, Integer> {

    List<Raza> findByIdEspecie(Integer idEspecie);

}
