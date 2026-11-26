
package com.redHuellas.red_huellas_api.repository;

import com.redHuellas.red_huellas_api.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {

    @Query(value = """
        SELECT u.*
        FROM usuarios u
        INNER JOIN personas_contactos pc
            ON pc.id_persona = u.id_persona
        INNER JOIN contactos c
            ON c.id_contacto = pc.id_contacto
        WHERE LOWER(c.correo) = LOWER(:correo)
        LIMIT 1
        """, nativeQuery = true)
    Optional<Usuario> buscarPorCorreo(@Param("correo") String correo);
}
