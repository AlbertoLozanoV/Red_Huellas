
package com.redHuellas.red_huellas_api.repository;

import com.redHuellas.red_huellas_api.entity.TokenRecuperacion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TokenRecuperacionRepository extends JpaRepository<TokenRecuperacion, Integer> {

    Optional<TokenRecuperacion> findByToken(String token);

    void deleteByIdUsuario(Integer idUsuario);
}
