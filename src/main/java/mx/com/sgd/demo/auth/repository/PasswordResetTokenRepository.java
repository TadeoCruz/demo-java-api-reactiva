package mx.com.sgd.demo.auth.repository;

import org.springframework.data.mongodb.repository.ReactiveMongoRepository;

import reactor.core.publisher.Mono;

/**
 * Repositorio para gestionar los tokens de recuperación de contraseña.
 * Permite almacenar tokens temporales vinculados al correo electrónico del usuario.
 */
public interface PasswordResetTokenRepository extends ReactiveMongoRepository<mx.com.sgd.demo.auth.model.PasswordResetToken, String> {

	Mono<mx.com.sgd.demo.auth.model.PasswordResetToken> findByToken(String token);
	
	Mono<Void> deleteByEmail(String email);

}
