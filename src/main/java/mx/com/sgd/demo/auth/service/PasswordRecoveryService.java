package mx.com.sgd.demo.auth.service;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import lombok.AllArgsConstructor;
import mx.com.sgd.demo.auth.model.PasswordResetToken;
import mx.com.sgd.demo.auth.repository.PasswordResetTokenRepository;
import mx.com.sgd.demo.auth.repository.UsuarioRepository;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

/** * Servicio para manejar la recuperación de contraseñas.
 * Incluye la generación de tokens, validación y actualización de contraseñas.
 * Utiliza programación reactiva para mantener la eficiencia y escalabilidad.
 */
@Service
@AllArgsConstructor
public class PasswordRecoveryService {
	
	private final UsuarioRepository usuarioRepository;
	 
	private final PasswordResetTokenRepository tokenRepository;
	
	private final EmailService emailService;
	
	private final PasswordEncoder passwordEncoder;

	/**
	 * Solicita la recuperación de contraseña para un correo electrónico dado.
	 * Si el correo existe, se genera un token y se envía un correo con las instrucciones.
	 * Por seguridad, no se confirma si el correo existe o no.
	 *
	 * @param email El correo electrónico del usuario que solicita la recuperación.
	 * @return Un Mono que completa cuando se ha procesado la solicitud.
	 */
	public Mono<Void> solicitarRecuperacion(String email) {
		
        return usuarioRepository.findByEmail(email)
            .switchIfEmpty(Mono.error(new RuntimeException("Si el correo existe, recibirás instrucciones."))) // Seguridad: no confirmar si existe o no
            .flatMap(_ -> {
                String token = UUID.randomUUID().toString();
                PasswordResetToken resetToken = new PasswordResetToken(email, token, Instant.now().plus(Duration.ofMinutes(15)));
                
                return tokenRepository.save(resetToken)
                    .flatMap(_ -> emailService.enviarCorreoRecuperacion(email, token));
            })
            .then();
    }

	/**
	 * Resetea la contraseña utilizando un token válido.
	 * Verifica que el token exista y no haya expirado, luego actualiza la contraseña del usuario.
	 *
	 * @param token El token de recuperación recibido por correo.
	 * @param newPassword La nueva contraseña que el usuario desea establecer.
	 * @return Un Mono que completa cuando se ha reseteado la contraseña o emite un error si el token es inválido.
	 */
    public Mono<Void> resetearPassword(String token, String newPassword) {
    	
        return tokenRepository.findByToken(token)
            .filter(t -> t.getExpiryDate().isAfter(Instant.now()))
            .switchIfEmpty(Mono.error(new RuntimeException("El enlace ha expirado o ya fue utilizado."))) // Seguridad: mensaje genérico
            .flatMap(t -> usuarioRepository.findByEmail(t.getEmail())
                .flatMap(user -> {
                    // Cifrado de la nueva contraseña en un hilo separado para no bloquear el Event Loop
                    return Mono.fromCallable(() -> passwordEncoder.encode(newPassword))
                        .subscribeOn(Schedulers.boundedElastic())
                        .flatMap(hash -> {
                            user.setPassword(hash);
                            return usuarioRepository.save(user);
                        });
                })
                .then(tokenRepository.delete(t)) // Borramos el token para que no se use de nuevo
            ).then();
    }
    
    /**
	 * Cambia la contraseña de un usuario autenticado.
	 * Verifica la contraseña actual antes de permitir el cambio.
	 *
	 * @param email El correo electrónico del usuario que desea cambiar su contraseña.
	 * @param oldPassword La contraseña actual del usuario.
	 * @param newPassword La nueva contraseña que el usuario desea establecer.
	 * @return Un Mono que completa cuando se ha cambiado la contraseña o emite un error si la contraseña actual es incorrecta.
	 */
    public Mono<Void> cambiarPassword(String email, String oldPassword, String newPassword) {
        return usuarioRepository.findByEmail(email)
            .flatMap(user -> {
                // 1. Validar password anterior
                return Mono.fromCallable(() -> passwordEncoder.matches(oldPassword, user.getPassword()))
                    .subscribeOn(Schedulers.boundedElastic())
                    .flatMap(matches -> {
                        if (!matches) return Mono.error(new RuntimeException("Contraseña actual incorrecta"));
                        
                        // 2. Cifrar y guardar la nueva
                        return Mono.fromCallable(() -> passwordEncoder.encode(newPassword))
                            .subscribeOn(Schedulers.boundedElastic())
                            .flatMap(hash -> {
                                user.setPassword(hash);
                                return usuarioRepository.save(user);
                            });
                    });
            })
            .then();
    }
    
}
