package GeoGasto.domain.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class PasswordResetEmailService {

    private final ObjectProvider<JavaMailSender> mailSenderProvider;

    @Value("${app.base-url:http://localhost:8081}")
    private String baseUrl;

    @Value("${app.password-reset.email.enabled:false}")
    private boolean enabled;

    @Value("${app.password-reset.from:no-reply@geogasto.local}")
    private String from;

    public void enviar(String email, String nombre, String token) {
        String base = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
        String link = base + "/reset-password.html?token=" + token;
        JavaMailSender sender = enabled ? mailSenderProvider.getIfAvailable() : null;

        if (sender == null) {
            log.warn("Recuperación de contraseña para {} ({}): {}", nombre, email, link);
            return;
        }

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(from);
            message.setTo(email);
            message.setSubject("[GeoGasto] Recupera tu contraseña");
            message.setText(
                    "Hola " + nombre + ":\n\n" +
                    "Recibimos una solicitud para cambiar tu contraseña de GeoGasto.\n" +
                    "Abre este enlace durante los próximos 30 minutos:\n\n" +
                    link + "\n\n" +
                    "Si no fuiste tú, ignora este mensaje.\n\n" +
                    "-- GeoGasto"
            );
            sender.send(message);
        } catch (Exception e) {
            log.warn("No se pudo enviar el email de recuperación a {}: {}", email, e.getMessage());
            log.warn("Enlace de recuperación para {}: {}", email, link);
        }
    }
}
