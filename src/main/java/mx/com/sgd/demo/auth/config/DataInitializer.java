package mx.com.sgd.demo.auth.config;

import java.util.Set;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import lombok.AllArgsConstructor;
import mx.com.sgd.demo.auth.model.Usuario;
import mx.com.sgd.demo.auth.repository.UsuarioRepository;
import reactor.core.publisher.Mono;

/**
 * Clase de configuración que se ejecuta al iniciar la aplicación para inicializar datos en la base de datos.
 * En este caso, se encarga de crear un usuario ADMIN si no existe ninguno en la colección de usuarios.
 * Utiliza programación reactiva para realizar las operaciones de forma no bloqueante.
 */
@Configuration
@AllArgsConstructor
public class DataInitializer implements CommandLineRunner {

	private final UsuarioRepository usuarioRepo;
    private final PasswordEncoder passwordEncoder;
	
	@Override
    public void run(String... args) {
        usuarioRepo.count()
            .flatMap(count -> {
                if (count == 0) {
                    return crearUsuarioRoot();
                }
                return Mono.empty();
            })
            .subscribe(); // En el arranque, nos suscribimos para ejecutar la cadena
    }

	/**
	 * Método privado que crea un usuario ADMIN con permisos administrativos completos.
	 * Este usuario se utiliza para administrar el sistema y tiene un rol específico "ROLE_ADMIN".
	 *
	 * @return Un Mono que emite el usuario creado una vez que se ha guardado en la base de datos.
	 */
    private Mono<Usuario> crearUsuarioRoot() {
    	
        Usuario root = Usuario.builder()
				.usuario("admin")
				.activo(true)
				.email("admin@miempresa.com")
				.password(passwordEncoder.encode("Admin2026!")) // Ciframos la contraseña inicial
				.nombre("Super Administrador")
				.roles(Set.of("ROLE_ADMIN"))
				.tenantId("SYSTEM_ADMIN")
				.build();

        return usuarioRepo.save(root).log("Usuario ROOT guardado en la base de datos.");
    }

}
