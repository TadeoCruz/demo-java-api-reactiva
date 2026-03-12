package mx.com.sgd.demo.auth.repository;

import org.springframework.data.mongodb.repository.ReactiveMongoRepository;

import mx.com.sgd.demo.auth.model.Usuario;
import reactor.core.publisher.Mono;

public interface UsuarioRepository extends ReactiveMongoRepository<Usuario, String> {
	
	/**
	 * Busca un usuario por su email. Retorna un Mono que emitirá el usuario encontrado o estará vacío si no se encuentra.
	 */
	Mono<Usuario> findByEmail(String email);
	
	/**
	 * Busca un usuario por su nombre de usuario. Retorna un Mono que emitirá el usuario encontrado o estará vacío si no se encuentra.
	 */
	Mono<Usuario> findByUsuario(String usuario);
}
