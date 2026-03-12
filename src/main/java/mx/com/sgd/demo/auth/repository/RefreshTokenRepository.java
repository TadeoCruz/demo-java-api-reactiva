/**
 * 
 */
package mx.com.sgd.demo.auth.repository;

import org.springframework.data.mongodb.repository.ReactiveMongoRepository;

import mx.com.sgd.demo.auth.model.RefreshToken;
import reactor.core.publisher.Mono;

/**
 * 
 */
public interface RefreshTokenRepository extends ReactiveMongoRepository<RefreshToken, String> {
	
	/**
	 * Busca un Refresh Token por su token string. Retorna un Mono que emitirá el token encontrado o estará vacío si no se encuentra.
	 */
	Mono<RefreshToken> findByToken(String token);
	
	/**
	 * Busca un Refresh Token por el ID del usuario. Retorna un Mono que emitirá
	 * el token encontrado o estará vacío si no se encuentra. Esto es útil para invalidar tokens antiguos al generar uno nuevo.
	 * Dado que cada usuario debería tener un solo Refresh Token activo, esta consulta es fundamental para mantener la seguridad.
	 * Además, al vincular el token al tenantId, podemos asegurarnos de que solo los tokens asociados a la liga correcta sean válidos.
	 * Esto ayuda a prevenir ataques de token reuse y garantiza que los tokens sean específicos para cada usuario y su liga.
	 * En un escenario multi-tenant, es crucial que los tokens estén correctamente asociados al tenantId para mantener el aislamiento entre ligas.
	 * Al eliminar los tokens antiguos al generar uno nuevo, podemos reducir el riesgo de que un token comprometido sea reutilizado por un atacante.
	 * En resumen, esta consulta es esencial para mantener la seguridad y la integridad de la autenticación en un entorno multi-tenant.
	 **/
    Mono<Void> deleteByUserId(String userId);
    
    /**
	 * Elimina un Refresh Token por su token string. Esto es útil para invalidar un token específico, por ejemplo, cuando un usuario cierra sesión o se detecta actividad sospechosa.
	 * Al eliminar el token por su valor, podemos asegurarnos de que solo ese token específico sea invalidado, sin afectar otros tokens que el usuario pueda tener (en caso de múltiples dispositivos).
	 * En un entorno multi-tenant, es importante que la eliminación del token también considere el tenantId para garantizar que solo los tokens asociados a la liga correcta sean afectados.
	 * Esto ayuda a mantener la seguridad y el aislamiento entre ligas, evitando que un token comprometido en una liga pueda afectar a usuarios de otras ligas.
	 * En resumen, esta consulta es fundamental para mantener la seguridad y la integridad de la autenticación al permitir la invalidación específica de tokens en un entorno multi-tenant.
	 **/
    Mono<Void> deleteByToken(String token);
	
}
