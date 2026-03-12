package mx.com.sgd.demo.auth.service;

import java.time.Instant;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import mx.com.sgd.demo.auth.config.security.JwtProvider;
import mx.com.sgd.demo.auth.config.security.JwtUsuario;
import mx.com.sgd.demo.auth.model.RefreshToken;
import mx.com.sgd.demo.auth.model.response.TokenRefreshResponse;
import mx.com.sgd.demo.auth.repository.RefreshTokenRepository;
import mx.com.sgd.demo.auth.repository.UsuarioRepository;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
public class RefreshTokenService {

	private final RefreshTokenRepository refreshTokenRepository;

	private final UsuarioRepository usuarioRepository;

	private final JwtProvider jwtProvider;
	
	@Value("${jwt.refreshExpiration}")
	private Long refreshTokenDurationSeg;

	/**
	 * Crea un nuevo Refresh Token y lo guarda en MongoDB. Vinculamos el token al
	 * userId y al tenantId para mantener el aislamiento.
	 */
	public Mono<RefreshToken> createRefreshToken(String userId, String tenantId) {

		RefreshToken refreshToken = new RefreshToken();

		// Vinculamos al usuario con el token para poder invalidar tokens específicos por usuario o tenant si es necesario
		refreshToken.setUserId(userId);
		refreshToken.setTenantId(tenantId);

		// Generamos un identificador único y seguro
		refreshToken.setToken(UUID.randomUUID().toString());

		// Calculamos la fecha de expiración usando Instant (Java 8+)
		refreshToken.setExpiryDate(Instant.now().plusSeconds(refreshTokenDurationSeg));

		// Guardamos en MongoDB
//        return refreshTokenRepository.deleteByUserId(userId) // Eliminamos tokens anteriores para ese usuario (opcional, dependiendo de la política de tokens)
//			.then(refreshTokenRepository.save(refreshToken)); // Guardamos el nuevo token

		return refreshTokenRepository.save(refreshToken);

	}

	public Mono<TokenRefreshResponse> refreshToken(String refreshTokenStr) {

		// Busca el token en la base de datos, verifica su validez, y si es correcto,
		// genera un nuevo Access Token y un nuevo Refresh Token (Rotación).
		return findByToken(refreshTokenStr)
				.switchIfEmpty(Mono.error(new RuntimeException("Refresh Token no encontrado.")))

				// 1. Verificamos que el token no haya expirado
				.flatMap(veryToken -> verifyExpiration(veryToken)).flatMap(token -> {

					// 2. OBTENEMOS el usuario asociado al token
					return usuarioRepository.findById(token.getUserId())
							.switchIfEmpty(Mono.error(new RuntimeException("Usuario no encontrado")))
							.flatMap(usuario -> {

								// 3. GENERAMOS un Access Token nuevo
								String nuevoAccessToken = jwtProvider.createToken(
										new JwtUsuario(usuario.getUsuario(), usuario.getEmail(), usuario.getTenantId(),
												usuario.getRoles().toArray(String[]::new) ));

								// 4. GENERAMOS un Refresh Token nuevo (Rotación)
								return this.createRefreshToken(usuario.getId(), usuario.getTenantId())
										.map(nuevoRefreshToken -> {

											// 5. Retornamos ambos tokens al cliente
											return new TokenRefreshResponse(nuevoAccessToken,
													nuevoRefreshToken.getToken());
										});
							});

				});

	}

	/**
	 * Busca el token en la base de datos.
	 * 
	 * @param token El token de refresco a buscar.
	 */
	public Mono<RefreshToken> findByToken(String token) {
		return refreshTokenRepository.findByToken(token);
	}

	/**
	 * Verifica si el token sigue siendo válido. Si ya expiró, lo elimina de la BD y
	 * lanza una excepción.
	 * 
	 * @param token El token de refresco a verificar.
	 */
	public Mono<RefreshToken> verifyExpiration(RefreshToken token) {
		if (token.getExpiryDate().isBefore(Instant.now())) {
			return refreshTokenRepository.delete(token)
					.then(Mono.error(new RuntimeException("Refresh token expirado")));
		}
		return Mono.just(token);
	}

	/**
	 * Elimina el token (Útil para el endpoint de Logout).
	 * 
	 * @param userId El ID del usuario para el cual se eliminarán los tokens de
	 *               refresco.
	 * @return
	 */
	public Mono<Void> deleteByUserId(String userId) {
		return refreshTokenRepository.deleteByUserId(userId);
	}

	/**
	 * Elimina el token (Útil para el endpoint de Logout).
	 * 
	 * @param token El token de refresco específico que se desea eliminar.
	 * @return
	 */
	public Mono<Void> deleteByToken(String token) {
		return refreshTokenRepository.deleteByToken(token);
	}
}