
package com.redHuellas.red_huellas_api.service;

import com.redHuellas.red_huellas_api.entity.Usuario;
import com.redHuellas.red_huellas_api.entity.TokenRecuperacion;
import com.redHuellas.red_huellas_api.repository.UsuarioRepository;
import com.redHuellas.red_huellas_api.repository.TokenRecuperacionRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Optional;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@Service
public class RecuperacionPasswordService {

    private final UsuarioRepository usuarioRepository;
    private final TokenRecuperacionRepository tokenRepository;
    private final CorreoService correoService;

    @Value("${app.frontend.url}")
    private String frontendUrl;

    private final SecureRandom secureRandom = new SecureRandom();

    public RecuperacionPasswordService(
            UsuarioRepository usuarioRepository,
            TokenRecuperacionRepository tokenRepository,
            CorreoService correoService) {

        this.usuarioRepository = usuarioRepository;
        this.tokenRepository = tokenRepository;
        this.correoService = correoService;
    }

    @Transactional
    public void solicitarRecuperacion(String correo) {

        String correoNormalizado = correo.trim().toLowerCase();

        Optional<Usuario> resultado =
                usuarioRepository.buscarPorCorreo(correoNormalizado);

        // No revelamos si una cuenta está registrada o no.
        if (resultado.isEmpty()) {
            return;
        }

        Usuario usuario = resultado.get();

        // Eliminar solicitudes anteriores del mismo usuario.
        tokenRepository.deleteByIdUsuario(usuario.getIdUsuario());

        // Generar un token aleatorio seguro.
        byte[] bytes = new byte[32];
        secureRandom.nextBytes(bytes);

        String tokenOriginal = Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(bytes);

        // Guardar únicamente el hash del token.
        String tokenHash = generarHash(tokenOriginal);

        TokenRecuperacion nuevoToken = new TokenRecuperacion();

        nuevoToken.setToken(tokenHash);
        nuevoToken.setIdUsuario(usuario.getIdUsuario());
        nuevoToken.setFechaExpiracion(
                LocalDateTime.now().plusMinutes(15)
        );
        nuevoToken.setUtilizado(false);

        tokenRepository.save(nuevoToken);

        // Construir el enlace que recibirá el usuario.
        String enlace = frontendUrl.replaceAll("/+$", "")
                + "/cuenta/restablecer-password?token="
                + tokenOriginal;

        correoService.enviarCorreoRecuperacion(
                correoNormalizado,
                enlace
        );
    }

    private String generarHash(String token) {

        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    token.getBytes(java.nio.charset.StandardCharsets.UTF_8)
            );

            return HexFormat.of().formatHex(hash);

        } catch (Exception e) {
            throw new RuntimeException(
                    "Error al generar el hash del token.", e
            );
        }
    }

    @Transactional
public void restablecerPassword(String tokenOriginal, String nuevaPassword) {

    if (tokenOriginal == null || tokenOriginal.isBlank()) {
        throw new IllegalArgumentException("El enlace de recuperación no es válido.");
    }

    if (nuevaPassword == null || nuevaPassword.length() < 8) {
        throw new IllegalArgumentException("La contraseña debe tener al menos 8 caracteres.");
    }

    // Convertir el token recibido a su hash
    String tokenHash = generarHash(tokenOriginal);

    // Buscar el token en la base de datos
    TokenRecuperacion token = tokenRepository.findByToken(tokenHash)
        .orElseThrow(() -> new IllegalArgumentException(
            "El enlace de recuperación no es válido o ya fue utilizado."
        ));

    // Comprobar que no haya sido utilizado
    if (Boolean.TRUE.equals(token.getUtilizado())) {
        throw new IllegalArgumentException("Este enlace ya fue utilizado.");
    }

    // Comprobar que no haya expirado
    if (!token.getFechaExpiracion().isAfter(LocalDateTime.now())) {
        throw new IllegalArgumentException("El enlace de recuperación ha expirado.");
    }

    // Buscar al usuario
    Usuario usuario = usuarioRepository.findById(token.getIdUsuario())
        .orElseThrow(() -> new IllegalArgumentException(
            "No se encontró el usuario asociado."
        ));

    // Actualizar contraseña utilizando BCrypt
    BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    usuario.setPasswordHash(passwordEncoder.encode(nuevaPassword));
    usuarioRepository.save(usuario);

    // Marcar el token como utilizado
    token.setUtilizado(true);
    tokenRepository.save(token);
}

}
