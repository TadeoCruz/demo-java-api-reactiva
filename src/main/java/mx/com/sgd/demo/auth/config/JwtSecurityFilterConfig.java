package mx.com.sgd.demo.auth.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.SecurityWebFiltersOrder;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.web.server.adapter.ForwardedHeaderTransformer;

/**
 * Configuración de seguridad para la aplicación utilizando Spring Security en un entorno reactivo.
 * Se define una cadena de filtros de seguridad que maneja la autenticación y autorización de las solicitudes entrantes.
 * Se deshabilita CSRF para APIs REST, se permiten ciertos endpoints sin autenticación y se agrega un filtro personalizado para validar tokens JWT.
 */
@Configuration
@EnableWebFluxSecurity
//@EnableReactiveMethodSecurity //Para usar @PreAuthorize en los controladores y servicios para controlar el acceso a métodos específicos según roles o permisos
public class JwtSecurityFilterConfig {

	/**
	 * Configuración de la cadena de filtros de seguridad para la aplicación.
	 * Se deshabilita CSRF para APIs REST, se permiten ciertos endpoints sin autenticación y se agrega un filtro personalizado para validar tokens JWT.
	 * @param http La configuración de seguridad HTTP para la aplicación.
	 * @param jwtFilter El filtro personalizado que valida los tokens JWT en las solicitudes entrantes.
	 * @return Una instancia de SecurityWebFilterChain que define la configuración de seguridad para la aplicación.
	 */
	@Bean
	SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http, JwtAuthenticationFilter jwtFilter) {
		return http
				.csrf(ServerHttpSecurity.CsrfSpec::disable) // Deshabilitar CSRF para APIs REST
				.formLogin(ServerHttpSecurity.FormLoginSpec::disable) // Deshabilitar formulario de login de Spring Security en Swagger UI
				.authorizeExchange( exchanges -> exchanges
						.pathMatchers("/api/auth/**").permitAll() // Permitir acceso a endpoints de autenticación
						.pathMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**", "/actuator/**").permitAll() // Permitir acceso a la documentación de Swagger/OpenAPI
						.pathMatchers("/api/admin/**").hasRole("ADMIN") // Restringir acceso a endpoints de administración
						.anyExchange().authenticated() // Requerir autenticación para cualquier otro endpoint
					)
				.addFilterAt(jwtFilter, SecurityWebFiltersOrder.AUTHENTICATION) // Agregar el filtro de autenticación JWT
				.build();
	}
	
	/**
	 * Configuración del ForwardedHeaderTransformer para manejar correctamente los encabezados de proxy inverso.
	 * Esto es especialmente importante si la aplicación se despliega detrás de un proxy o balanceador de carga, ya que permite que la aplicación reconozca la dirección IP original del cliente y el esquema de la solicitud (HTTP/HTTPS).
	 * Sin esta configuración, la aplicación podría no funcionar correctamente en entornos de producción donde se utilizan proxies inversos.
	 * @return Una instancia de ForwardedHeaderTransformer que transforma los encabezados de proxy inverso para que la aplicación pueda manejar correctamente las solicitudes entrantes.
	 */
	@Bean
    ForwardedHeaderTransformer forwardedHeaderTransformer() {
        return new ForwardedHeaderTransformer();
    }
	
}
