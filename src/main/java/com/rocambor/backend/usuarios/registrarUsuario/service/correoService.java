package com.rocambor.backend.usuarios.registrarUsuario.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class correoService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String correoEmisor;

    public correoService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void enviarCodigoVerificacion(String destino, String codigo) {
        SimpleMailMessage mensaje = new SimpleMailMessage();
        mensaje.setFrom(correoEmisor);
        mensaje.setTo(destino);
        mensaje.setSubject("Código de verificación - Rocambor");
        mensaje.setText(
                "Hola,\n\n" +
                        "Tu código de verificación para completar tu registro en Rocambor es: " + codigo + "\n\n" +
                        "Este código vence en 15 minutos.\n\n" +
                        "Saludos,\nEquipo Rocambor"
        );

        mailSender.send(mensaje);
    }

}
