package mx.com.sgd.demo.auth.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import lombok.AllArgsConstructor;
import mx.com.sgd.demo.auth.model.Usuario;
import mx.com.sgd.demo.auth.model.request.UsuarioRequest;
import mx.com.sgd.demo.auth.model.response.UsuarioResponse;
import mx.com.sgd.demo.auth.repository.UsuarioRepository;
import reactor.core.publisher.Mono;

/**
 * Servicio para manejar la lógica de negocio relacionada con los usuarios, como el registro y la desactivación de cuentas.
 */
@Service
@AllArgsConstructor
public class UsuarioService {
	
	private final UsuarioRepository usuarioRepository;
	
	private final PasswordEncoder passwordEncoder;

	/**
	 * Registra un nuevo usuario en el sistema. La contraseña se cifra antes de guardarla en la base de datos.
	 * @param nuevoUsuario {@link UsuarioRequest}
	 * @return {@link UsuarioResponse}
	 */
	public Mono<UsuarioResponse> registrarUsuario(UsuarioRequest nuevoUsuario) {
		
		Usuario nuevoUsr = Usuario.builder()
				.usuario(nuevoUsuario.usuario())
				.nombre(nuevoUsuario.nombre())
				.email(nuevoUsuario.email())
//				.password(nuevoUsuario.password()) // Aquí deberías cifrar la contraseña antes de guardarla
				.password( passwordEncoder.encode(nuevoUsuario.password() )) // Aquí deberías cifrar la contraseña antes de guardarla
				.roles(nuevoUsuario.roles())
				.tenantId(nuevoUsuario.tenantId())
				.fotoPerfil(nuevoUsuario.fotoPerfil())
				.build();
		
		return Mono.deferContextual(ctx -> {
			
			// 1. Recuperamos el tenantId del contexto reactivo (inyectado por el Filtro)
			String tenantId = ctx.get("tenantId"); // Obtiene el tenantId del contexto
			
			// 2. se asigna el tenantId al nuevo usuario para garantizar que esté asociado correctamente
			nuevoUsr.setTenantId(tenantId); 
			
			return Mono.just(nuevoUsr);
			
		}).flatMap(usr -> {
			// Verificar si el email ya está registrado
			return usuarioRepository.findByEmail(usr.getEmail())
					// Si el email ya existe, emitimos un error con un mensaje claro
					.flatMap(_ -> Mono.<Usuario>error(new RuntimeException("El email ya está registrado")))
					.switchIfEmpty(
						// Verificar si el nombre de usuario ya está registrado
						usuarioRepository.findByUsuario(usr.getUsuario())
						// Si el nombre de usuario ya existe, emitimos un error con un mensaje claro
							.flatMap(_ -> Mono.<Usuario>error(new RuntimeException("El nombre de usuario ya está registrado")))
							.switchIfEmpty(usuarioRepository.save(usr)) // Si no hay conflictos, continúa con el usuario nuevo
					);
		
		}).map(usr -> new UsuarioResponse(
				usr.getId(),
				usr.getUsuario(),
				usr.getEmail(),
				usr.getNombre(),
				usr.getTenantId(),
				usr.getRoles(),
				usr.getFotoPerfil()
				));
	}
	
	/**
	 * Desactiva un usuario sin eliminarlo de la base de datos. 
	 * @param usuarioId
	 * @return
	 */
	public Mono<UsuarioResponse> desactivarUsuario(String usuarioId) {
		
		return usuarioRepository.findById(usuarioId)
				.flatMap(usr -> {
					usr.setActivo(false); // Desactiva la cuenta
					return usuarioRepository.save(usr);
				})
				.map(usr -> new UsuarioResponse(
						usr.getId(),
						usr.getUsuario(),
						usr.getEmail(),
						usr.getNombre(),
						usr.getTenantId(),
						usr.getRoles(),
						usr.getFotoPerfil()
						));
		
	}
	
}