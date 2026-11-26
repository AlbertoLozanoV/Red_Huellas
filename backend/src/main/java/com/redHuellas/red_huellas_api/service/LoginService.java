package com.redHuellas.red_huellas_api.service;

import com.redHuellas.red_huellas_api.dto.LoginRequest;
import com.redHuellas.red_huellas_api.dto.LoginResponse;

import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@Service
public class LoginService {

    private final JdbcTemplate jdbcTemplate;

    private final BCryptPasswordEncoder passwordEncoder =
            new BCryptPasswordEncoder();

    public LoginService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public LoginResponse iniciarSesion(LoginRequest datos) {

        // 1. Validar campos

        if (datos.correo() == null || datos.correo().isBlank()
                || datos.password() == null || datos.password().isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Correo y contraseña son obligatorios"
            );
        }

        String correo = datos.correo().trim().toLowerCase();
        String password = datos.password();

        // 2. Consultar usuario y sus datos relacionados

        String sql = """
            SELECT
                u.id_usuario,
                u.id_persona,
                u.id_rol,
                u.password_hash,
                u.activo,
                p.nombre,
                p.apellido,
                c.correo
            FROM usuarios u
            INNER JOIN personas p
                ON u.id_persona = p.id_persona
            INNER JOIN personas_contactos pc
                ON p.id_persona = pc.id_persona
            INNER JOIN contactos c
                ON pc.id_contacto = c.id_contacto
            WHERE LOWER(c.correo) = ?
        """;

        List<UsuarioLogin> resultados = jdbcTemplate.query(
                sql,
                (rs, rowNum) -> new UsuarioLogin(
                        rs.getInt("id_usuario"),
                        rs.getInt("id_persona"),
                        rs.getInt("id_rol"),
                        rs.getString("password_hash"),
                        rs.getBoolean("activo"),
                        rs.getString("nombre"),
                        rs.getString("apellido"),
                        rs.getString("correo")
                ),
                correo
        );

        // 3. Verificar que exista una cuenta

        if (resultados.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Correo o contraseña incorrectos"
            );
        }

        UsuarioLogin usuario = resultados.get(0);

        // 4. Verificar estado de la cuenta

        if (!usuario.activo()) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Correo o contraseña incorrectos"
            );
        }

        // 5. Comparar contraseña con BCrypt

        if (!passwordEncoder.matches(password, usuario.passwordHash())) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Correo o contraseña incorrectos"
            );
        }

        // 6. Devolver información pública

        return new LoginResponse(
                usuario.idUsuario(),
                usuario.idPersona(),
                usuario.idRol(),
                usuario.nombre(),
                usuario.apellido(),
                usuario.correo(),
                "Inicio de sesión correcto"
        );
    }

    // Representación interna de los datos consultados.
    // Nunca se devuelve directamente al frontend.

    private record UsuarioLogin(
            Integer idUsuario,
            Integer idPersona,
            Integer idRol,
            String passwordHash,
            Boolean activo,
            String nombre,
            String apellido,
            String correo
    ) {}
}