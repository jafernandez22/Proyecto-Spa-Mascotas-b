package com.example.spamascotas.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${app.base-url}")
    private String baseUrl;

    public void enviarCodigoVerificacion(String destino, String codigo) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(destino);
        message.setSubject("Código de verificación - Spa Mascotas");
        message.setText("""
            Tu código de verificación es: %s
            
            Válido por 5 minutos.
            
            Si no solicitaste este código, ignora este mensaje.
            
            Saludos,
            El equipo de Spa Mascotas
            """.formatted(codigo));
        try {
            mailSender.send(message);
        } catch (Exception e) {
            System.out.println("=== CÓDIGO DE VERIFICACIÓN para " + destino + ": " + codigo + " ===");
        }
    }

    public void enviarLinkActivacion(String destino, String token) {
        String activationLink = baseUrl + "/auth/activate?token=" + token;

        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(destino);
        message.setSubject("Activa tu cuenta - Spa Mascotas");
        message.setText("""
            ¡Bienvenido a Spa Mascotas!
            
            Para activar tu cuenta, haz clic en el siguiente enlace:
            %s
            
            Este enlace expirará en 15 minutos.
            
            Si no solicitaste esta cuenta, ignora este mensaje.
            
            Saludos,
            El equipo de Spa Mascotas
            """.formatted(activationLink));
        try {
            mailSender.send(message);
        } catch (Exception e) {
            System.out.println("=== LINK DE ACTIVACIÓN para " + destino + ": " + activationLink + " ===");
        }
    }

    public void enviarNotificacion(String destino, String asunto, String cuerpo) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(destino);
        message.setSubject(asunto);
        message.setText(cuerpo);
        try {
            mailSender.send(message);
        } catch (Exception e) {
            System.out.println("=== NOTIFICACIÓN para " + destino + " - " + asunto + " ===");
        }
    }
}