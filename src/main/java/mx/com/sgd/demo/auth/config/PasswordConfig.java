package mx.com.sgd.demo.auth.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * Configuración de seguridad relacionada con el manejo de contraseñas en la aplicación.
 * Define un bean de BCryptPasswordEncoder que se utiliza para cifrar las contraseñas de los usuarios antes de almacenarlas en la base de datos.
 * El uso de BCrypt proporciona una capa adicional de seguridad al proteger las contraseñas contra ataques de fuerza bruta y rainbow tables.
 */
@Configuration
public class PasswordConfig {

	@org.springframework.context.annotation.Bean
	BCryptPasswordEncoder passwordEncoder() {
		
		/**
		 * El costo de 10 es un buen punto de partida para la mayoría de las aplicaciones en 2024.
		 * Proporciona una buena seguridad sin afectar demasiado el rendimiento.
		 * Si tu aplicación tiene requisitos de seguridad más altos o si el rendimiento no es una preocupación, puedes considerar aumentar a 12.
		 * Sin embargo, ten en cuenta que cada incremento en el costo duplica el tiempo necesario para generar el hash, así que prueba y ajusta según tus necesidades específicas.
		 */
		return new BCryptPasswordEncoder(10);
	}
}
