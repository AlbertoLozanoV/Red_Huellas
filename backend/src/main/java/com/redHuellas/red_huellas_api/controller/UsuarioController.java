
package com.redHuellas.red_huellas_api.controller;

import com.redHuellas.red_huellas_api.entity.Usuario;
import com.redHuellas.red_huellas_api.repository.UsuarioRepository;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/usuarios")
@CrossOrigin(origins = "https://reddehuellas.serveousercontent.com")
public class UsuarioController {

    private final UsuarioRepository usuarioRepository;
    private final BCryptPasswordEncoder passwordEncoder =
            new BCryptPasswordEncoder();

    public UsuarioController(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    // READ: consultar todos los usuarios
    @GetMapping
    public List<Usuario> obtenerUsuarios() {
        return usuarioRepository.findAll();
    }

    // READ: consultar un usuario por ID
    @GetMapping("/{id}")
    public Usuario obtenerUsuarioPorId(@PathVariable Integer id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Usuario no encontrado"
                ));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Usuario crearUsuario(@RequestBody Usuario usuario) {

        if (usuario.getPasswordHash() == null
                || usuario.getPasswordHash().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La contraseña es obligatoria"
            );
        }

        usuario.setIdUsuario(null);
        usuario.setPasswordHash(
                passwordEncoder.encode(usuario.getPasswordHash())
        );

        if (usuario.getActivo() == null) {
            usuario.setActivo(true);
        }

        if (usuario.getIdRol() == null) {
            usuario.setIdRol(1);
        }

        return usuarioRepository.save(usuario);
    }


    @PutMapping("/{id}")
    public Usuario actualizarUsuario(
            @PathVariable Integer id,
            @RequestBody Usuario datos) {

        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Usuario no encontrado"
                ));

        if (datos.getIdPersona() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El ID de la persona es obligatorio"
            );
        }

        usuario.setIdPersona(datos.getIdPersona());

        if (datos.getIdRol() != null) {
            usuario.setIdRol(datos.getIdRol());
        }

        if (datos.getPasswordHash() != null
                && !datos.getPasswordHash().isBlank()) {
            usuario.setPasswordHash(
                    passwordEncoder.encode(datos.getPasswordHash())
            );
        }

        if (datos.getActivo() != null) {
            usuario.setActivo(datos.getActivo());
        }

        return usuarioRepository.save(usuario);
    }


@PutMapping("/{id}/cambiar-password")
public ResponseEntity<Map<String, String>> cambiarPassword(
        @PathVariable Integer id,
        @RequestBody CambiarPasswordRequest datos) {

    Usuario usuario = usuarioRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Usuario no encontrado"
            ));

    if (datos.passwordActual() == null
            || datos.passwordActual().isBlank()
            || datos.passwordNueva() == null
            || datos.passwordNueva().isBlank()) {

        throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Debes proporcionar ambas contraseñas"
        );
    }

    if (datos.passwordNueva().length() < 8) {
        throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "La nueva contraseña debe tener al menos 8 caracteres"
        );
    }

    if (!passwordEncoder.matches(
            datos.passwordActual(),
            usuario.getPasswordHash())) {

        throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "La contraseña actual es incorrecta"
        );
    }

    if (passwordEncoder.matches(
            datos.passwordNueva(),
            usuario.getPasswordHash())) {

        throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "La nueva contraseña debe ser diferente"
        );
    }

    usuario.setPasswordHash(
            passwordEncoder.encode(datos.passwordNueva())
    );

    usuarioRepository.save(usuario);

    return ResponseEntity.ok(Map.of(
            "mensaje",
            "Contraseña actualizada correctamente"
    ));
}

public record CambiarPasswordRequest(
        String passwordActual,
        String passwordNueva
) {}


    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminarUsuario(@PathVariable Integer id) {

        if (!usuarioRepository.existsById(id)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Usuario no encontrado"
            );
        }

        usuarioRepository.deleteById(id);
    }
}
