package mx.com.sgd.demo.auth.service;

import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;

import jakarta.mail.internet.MimeMessage;
import lombok.AllArgsConstructor;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

/**
 * Servicio para enviar correos electrónicos relacionados con la recuperación de contraseñas.
 * Utiliza programación reactiva para evitar bloquear el Event Loop.
 */
@Service
@AllArgsConstructor
public class EmailService {
	
	private final JavaMailSender mailSender;
	
	private final SpringTemplateEngine templateEngine;

	/**
	 * Envía un correo de recuperación de contraseña al usuario.
	 * El correo incluye un token que el usuario puede usar para restablecer su contraseña.
	 *
	 * @param email El correo electrónico del destinatario.
	 * @param token El token de recuperación que se incluirá en el correo.
	 * @return Un Mono que completa cuando se ha enviado el correo.
	 */
	public Mono<Void> enviarCorreoRecuperacion(String email, String token) {
		
		// Utilizamos Mono.fromRunnable para ejecutar el envío de correo en un hilo separado, evitando bloquear el Event Loop
		return Mono.fromRunnable(() -> {
		try {
			
			// Preparar el contexto para Thymeleaf con las variables necesarias para el template de correo de recuperación de contraseña
			Context thymeleafContext = new Context();
			thymeleafContext.setVariable("token", token);
			thymeleafContext.setVariable("email", email);
			
			// Procesar el template de correo de recuperación de contraseña con Thymeleaf
			String htmlContent = templateEngine.process("recuperacion-pwd", thymeleafContext);
			
			// Crear el mensaje de correo utilizando JavaMailSender
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            // Configurar el correo: destinatario, asunto y contenido HTML
            helper.setTo(email);
            helper.setSubject("Código de Recuperación");
            helper.setText(htmlContent, true);
            mailSender.send(message);
            
        } catch (Exception e) {
            throw new RuntimeException("Error al enviar el correo a " + email, e);
        }
    })
    //Ejecutamos el envío (bloqueante) en un pool de hilos elástico
    .subscribeOn(Schedulers.boundedElastic())
    .then();
}
	
}
