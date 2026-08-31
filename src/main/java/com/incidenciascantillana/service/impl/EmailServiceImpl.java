package com.incidenciascantillana.service.impl;

import com.incidenciascantillana.service.EmailService;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
public class EmailServiceImpl implements EmailService {

    @Autowired
    private JavaMailSender mailSender;

    @Override
    public void sendVerificationEmail(String to, String token) throws MessagingException {
        String verificationUrl = "http://localhost:8083/api/auth/confirm?token=" + token;
        
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
        
        helper.setTo(to);
        helper.setSubject("Activa tu cuenta - Incidencias Cantillana");
        
        String htmlContent = 
            "<div style='font-family: sans-serif; background-color: #f4f4f4; padding: 20px;'>" +
                "<div style='max-width: 600px; margin: 0 auto; background-color: #ffffff; border-radius: 8px; overflow: hidden; box-shadow: 0 2px 4px rgba(0,0,0,0.1);'>" +
                    // Cabecera
                    "<div style='background-color: #2c3e50; padding: 20px; text-align: center;'>" +
                        "<h1 style='color: #ffffff; margin: 0; font-size: 24px;'>Incidencias Cantillana</h1>" +
                    "</div>" +
                    // Cuerpo
                    "<div style='padding: 30px; line-height: 1.6; color: #333333;'>" +
                        "<h2>¡Hola!</h2>" +
                        "<p>Gracias por unirte a nuestra plataforma. Para empezar a reportar y gestionar incidencias, primero debemos confirmar tu dirección de correo electrónico.</p>" +
                        "<div style='text-align: center; margin: 30px 0;'>" +
                            "<a href='" + verificationUrl + "' style='background-color: #3498db; color: #ffffff; padding: 15px 25px; text-decoration: none; border-radius: 5px; font-weight: bold; display: inline-block;'>Confirmar mi cuenta</a>" +
                        "</div>" +
                        "<p style='font-size: 0.9em; color: #7f8c8d;'>Si el botón no funciona, copia y pega este enlace en tu navegador:</p>" +
                        "<p style='font-size: 0.8em; word-break: break-all;'><a href='" + verificationUrl + "'>" + verificationUrl + "</a></p>" +
                    "</div>" +
                    // Pie de página
                    "<div style='background-color: #f9f9f9; padding: 20px; text-align: center; font-size: 12px; color: #95a5a6; border-top: 1px solid #eeeeee;'>" +
                        "<p>Este es un mensaje automático, por favor no respondas a este correo.</p>" +
                        "<p>&copy; 2026 Incidencias Cantillana</p>" +
                    "</div>" +
                "</div>" +
            "</div>";
        helper.setText(htmlContent, true);
        
        mailSender.send(message);
    }
}
