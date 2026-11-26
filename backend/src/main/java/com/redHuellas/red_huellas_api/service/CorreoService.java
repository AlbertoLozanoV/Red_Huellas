package com.redHuellas.red_huellas_api.service;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class CorreoService {

    private final JavaMailSender mailSender;

    public CorreoService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void enviarCorreoPrueba(String destinatario) {

        SimpleMailMessage mensaje = new SimpleMailMessage();

        mensaje.setTo(destinatario);
        mensaje.setSubject("Prueba de correo - Red de Huellas");
        mensaje.setText(
            "¡Hola!\n\n" +
            "Este es un correo de prueba enviado desde Red de Huellas.\n\n" +
            "La configuración de correo electrónico está funcionando correctamente."
        );

        mailSender.send(mensaje);
    }


public void enviarCorreoRecuperacion(String destinatario, String enlace) {

    SimpleMailMessage mensaje = new SimpleMailMessage();

    mensaje.setTo(destinatario);
    mensaje.setSubject("Recuperación de contraseña - Red de Huellas");

    mensaje.setText(
        "¡Hola!\n\n" +
        "Hemos recibido una solicitud para restablecer tu contraseña " +
        "en Red de Huellas.\n\n" +
        "Para crear una nueva contraseña, ingresa al siguiente enlace:\n\n" +
        enlace + "\n\n" +
        "Este enlace tiene una vigencia de 15 minutos y solamente puede utilizarse una vez.\n\n" +
        "Si no solicitaste este cambio, puedes ignorar este correo.\n\n" +
        "Atentamente,\n" +
        "Equipo de Red de Huellas"
    );

    mailSender.send(mensaje);
}

}