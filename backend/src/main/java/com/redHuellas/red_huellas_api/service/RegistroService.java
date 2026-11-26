package com.redHuellas.red_huellas_api.service;

import com.redHuellas.red_huellas_api.dto.RegistroRequest;
import com.redHuellas.red_huellas_api.dto.RegistroResponse;

import com.redHuellas.red_huellas_api.entity.Persona;
import com.redHuellas.red_huellas_api.entity.Contacto;
import com.redHuellas.red_huellas_api.entity.Usuario;

import com.redHuellas.red_huellas_api.repository.PersonaRepository;
import com.redHuellas.red_huellas_api.repository.ContactoRepository;
import com.redHuellas.red_huellas_api.repository.UsuarioRepository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

@Service
public class RegistroService {

    private final PersonaRepository personaRepository;
    private final ContactoRepository contactoRepository;
    private final UsuarioRepository usuarioRepository;
    private final JdbcTemplate jdbcTemplate;

    private final BCryptPasswordEncoder passwordEncoder =
            new BCryptPasswordEncoder();

    public RegistroService(
            PersonaRepository personaRepository,
            ContactoRepository contactoRepository,
            UsuarioRepository usuarioRepository,
            JdbcTemplate jdbcTemplate
    ) {
        this.personaRepository = personaRepository;
        this.contactoRepository = contactoRepository;
        this.usuarioRepository = usuarioRepository;
        this.jdbcTemplate = jdbcTemplate;
    }

    @Transactional
    public RegistroResponse registrar(RegistroRequest datos) {

        // 1. Validar los datos recibidos

        if (datos.nombre() == null || datos.nombre().isBlank()
                || datos.apellido() == null || datos.apellido().isBlank()
                || datos.correo() == null || datos.correo().isBlank()
                || datos.password() == null || datos.password().isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Todos los campos son obligatorios"
            );
        }

        String nombre = datos.nombre().trim();
        String apellido = datos.apellido().trim();
        String correo = datos.correo().trim().toLowerCase();
        String password = datos.password();

        if (nombre.length() > 80 || apellido.length() > 80
                || correo.length() > 150) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Uno o más campos exceden la longitud permitida"
            );
        }

        if (!correo.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El correo electrónico no es válido"
            );
        }
        
        if (password.length() < 8) {
    throw new ResponseStatusException(
            HttpStatus.BAD_REQUEST,
            "La contraseña debe tener al menos 8 caracteres"
    );
}

        if (password.length() > 72) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La contraseña no puede superar los 72 caracteres"
            );
        }

        // 2. Comprobar que el correo no esté registrado

        if (contactoRepository.existsByCorreoIgnoreCase(correo)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ya existe una cuenta registrada con ese correo"
            );
        }

        // 3. Crear Persona

        Persona persona = new Persona();
        persona.setNombre(nombre);
        persona.setApellido(apellido);

        persona = personaRepository.save(persona);

        // 4. Crear Contacto

        Contacto contacto = new Contacto();
        contacto.setCorreo(correo);

        contacto = contactoRepository.save(contacto);

        // 5. Crear relación Persona - Contacto

        jdbcTemplate.update(
                "INSERT INTO personas_contactos (id_persona, id_contacto) VALUES (?, ?)",
                persona.getIdPersona(),
                contacto.getIdContacto()
        );

        // 6. Crear Usuario

        Usuario usuario = new Usuario();
        usuario.setIdPersona(persona.getIdPersona());
        usuario.setIdRol(1);
        usuario.setPasswordHash(passwordEncoder.encode(password));
        usuario.setActivo(true);

        usuario = usuarioRepository.save(usuario);

        // 7. Devolver respuesta segura

        return new RegistroResponse(
                usuario.getIdUsuario(),
                persona.getIdPersona(),
                persona.getNombre(),
                persona.getApellido(),
                contacto.getCorreo(),
                "Usuario registrado correctamente"
        );
    }
}

