/**
 * 
 */
package mx.com.sgd.demo.auth.service;

import java.util.Set;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import com.google.api.client.json.webtoken.JsonWebSignature;
import com.google.api.client.json.webtoken.JsonWebToken.Payload;
import com.google.auth.oauth2.TokenVerifier;

import lombok.RequiredArgsConstructor;
import mx.com.sgd.demo.auth.config.security.JwtProvider;
import mx.com.sgd.demo.auth.config.security.JwtUsuario;
import mx.com.sgd.demo.auth.model.Usuario;
import mx.com.sgd.demo.auth.model.response.JwtResponse;
import mx.com.sgd.demo.auth.repository.UsuarioRepository;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

/**
 * 
 */
@Service
@RequiredArgsConstructor
public class AuthService {

	private final UsuarioRepository usuarioRepository;

	private final RefreshTokenService refreshTokenService;

	private final AuditService auditService;
	
	private final JwtProvider jwtProvider;

	private final BCryptPasswordEncoder encoder;
	
	
	/**
	 * El Client ID que obtienes en la Consola de Google Cloud private static
	 * final String CLIENT_ID = "tu-cliente-id.apps.googleusercontent.com";
	 */
	@Value("${google.client.id}")
	private String googleClientId;

	public Mono<JwtResponse> login(String email, String password, String ip) {

		return usuarioRepository.findByEmail(email)
				.log("Login attempt for email: " + email)
			.switchIfEmpty(Mono.error(new RuntimeException("Usuario no encontrado")))
			//1. Verificamos contraseña
			.filter( usr -> encoder.matches(password, usr.getPassword()) )
			.switchIfEmpty(
					
					auditService.registrarEvento("LOGIN_FAILURE", email, ip, null, "Intento de inicio de sesión fallido por contraseña incorrecta").then() // Registramos el intento fallido
					 .then(
							 Mono.error(new RuntimeException("Credenciales incorrectas"))
					)
					)
			//2. Generamos los tokens en paralelo
			.flatMap(usr -> {
				
				String accessToken = jwtProvider.createToken( new JwtUsuario(usr.getUsuario(), usr.getEmail(), usr.getTenantId(), usr.getRoles().toArray(String[]::new)));

				auditService.registrarEvento("LOGIN_SUCCESS", email, ip, usr.getTenantId(), "Inicio de sesión exitoso").then();
				
				return refreshTokenService.createRefreshToken(usr.getId(), usr.getTenantId())
					.map(rt -> new JwtResponse(
							accessToken, 
							rt.getToken(), 
							email, 
							usr.getNombre(),
							usr.getRoles(), 
							usr.getTenantId()
							));
				
			});
		
	}

	public Mono<JwtResponse> loginWithGoogle(String idTokenString) {
		
		return googleVerifyAndProcess(idTokenString)
				.flatMap( payload -> this.usuarioRepository.findByEmail(payload.getSubject() )
						.switchIfEmpty( crearNuevoUsuarioGoogle(payload) ))
				.flatMap(usuario -> {
					String accessToken = jwtProvider.createToken(new JwtUsuario(usuario.getUsuario(), usuario.getEmail(), usuario.getTenantId(), usuario.getRoles().toArray(String[]::new)));
					return refreshTokenService.createRefreshToken(usuario.getId(), usuario.getTenantId())
						.map(rt -> new JwtResponse(
								accessToken, 
								rt.getToken(), 
								usuario.getEmail(), 
								usuario.getNombre(),
								usuario.getRoles(), 
								usuario.getTenantId()
						));
				});
		
//		
//		try {
//            // 1. Configuramos el verificador con el Client ID de tu proyecto
////            IdTokenVerifier verifier = IdTokenVerifier.newBuilder()
////                    .setAudience(googleClientId)
////                    .build();
//			TokenVerifier verifier = TokenVerifier.newBuilder().setAudience(googleClientId).build();
//
//            // 2. Verificamos el token (esto valida firma, expiración y audiencia automáticamente)
////            IdToken idToken = verifier.verify(idTokenString);
//			
//			JsonWebSignature signature = verifier.verify(idTokenString);
//			
////			IdToken idToken
////            
////            if (idToken == null) {
////                throw new RuntimeException("Token de Google inválido");
////            }
////
////            // 3. Obtenemos el payload con los datos del usuario
////            IdToken.Payload payload = idToken.getPayload();
//			
//			Payload payload = signature.getPayload();
//          String email = payload.getIssuer() + "|" + payload.getSubject(); // Combinamos issuer y subject para evitar colisiones
//          String nombre = (String) payload.get("name");
////
////            // 4. Lógica de Negocio: Buscar o Crear
//            Usuario usuario = usuarioRepo.findByEmail(email)
//                .orElseGet(() -> {
//                    Usuario nuevo = new Usuario();
//                    nuevo.setEmail(email);
//                    nuevo.setNombre(nombre);
//                    nuevo.setRoles(Set.of("ROLE_USER")); // Rol base
//                    // tenantId es null hasta que el Presidente lo asigne
//                    return usuarioRepo.save(nuevo);
//                });
//
//            // 5. Generar la sesión propia del sistema
//            String accessToken = jwtProvider.createToken(usuario);
//            RefreshToken refreshToken = refreshTokenService.createRefreshToken(usuario.getId(), usuario.getTenantId());
//            
//			return new JwtResponse(accessToken, refreshToken.getToken(), usuario.getEmail(), usuario.getNombre(),
//					usuario.getRoles(), usuario.getTenantId(), usuario.getEquipoId());
//
//		} catch (Exception e) {
//			// El error puede ser por expiración del token o firma inválida
//			throw new RuntimeException("Fallo en la validación de identidad con Google: " + e.getMessage());
//		}

	}

	/**
	 * Verifica el token de Google, extrae la información del usuario y maneja la lógica de negocio para login o registro.
	 * @param idTokenString
	 * @return
	 */
	private Mono<Payload> googleVerifyAndProcess(String idTokenString) {
		
	    return Mono.fromCallable(() -> {
	    	
	        // La verificación de firma y expiración es una operación pesada
	    	TokenVerifier verifier = TokenVerifier.newBuilder()
	                .setAudience(googleClientId)
	                .build();
	    	
//	        IdTokenVerifier verifier = IdTokenVerifier.newBuilder()
//	                .setAudience(googleClientId)
//	                .build();

	        JsonWebSignature idToken = verifier.verify(idTokenString);
	        
	        if (idToken == null) {
	            throw new RuntimeException("El ID Token de Google no es válido o ha expirado");
	        }
	        
	        return idToken.getPayload();
	    })
	    // IMPORTANTE: Ejecutamos en un scheduler elástico porque la librería de Google es bloqueante
	    .subscribeOn(Schedulers.boundedElastic());
	}
	
	private Mono<Usuario> crearNuevoUsuarioGoogle(Payload payload) {
	    return Mono.defer(() -> {
	        Usuario nuevoUsuario = Usuario.builder()
	        		.usuario(payload.getSubject()) // Guardamos el Google ID para futuras referencias
	        		.email(payload.getSubject())
	        		.nombre(googleClientId)
	        		.fotoPerfil((String) payload.get("picture"))
	        		.build();
	        
//	        nuevoUsuario.setEmail(payload.getSubject()); // Usamos el subject del token como email (o podrías combinarlo con el issuer para evitar colisiones)
//	        nuevoUsuario.setNombre((String) payload.get("name"));
//	        nuevoUsuario.setFotoPerfil((String) payload.get("picture")); // Aprovechamos la foto de Google
//	        
	        // Asignamos el rol base. 
	        // Recuerda que el tenantId y equipoId quedarán nulos inicialmente.
	        nuevoUsuario.setRoles(Set.of("ROLE_USER"));
	        nuevoUsuario.setActivo(true);

	        return usuarioRepository.save(nuevoUsuario);
	        
	    });
	}
	
	

}
