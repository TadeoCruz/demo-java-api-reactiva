package mx.com.sgd.demo.auth.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;

/**
 * Configuración de OpenAPI para la documentación de la API REST utilizando Springdoc OpenAPI.
 * Define la información básica de la API, como el título, la versión y la descripción, así como los esquemas de seguridad para la autenticación JWT.
 */
@Configuration
public class OpenApiConfig {

	/**
	 * Configuración personalizada de OpenAPI para la documentación de la API REST.
	 * Define la información básica de la API, como el título, la versión y la descripción
	 * Además, se configura un esquema de seguridad para la autenticación JWT utilizando el tipo HTTP Bearer.
	 * Esto permitirá que la documentación de la API muestre claramente cómo se debe autenticar utilizando
	 * tokens JWT en las solicitudes a los endpoints protegidos.
	 * @return Una instancia de OpenAPI con la configuración personalizada para la documentación de la API REST.
	 * La configuración incluye la información de la API y el esquema de seguridad para JWT.
	 * Esta configuración es esencial para que los desarrolladores que consumen la API comprendan cómo interactuar con ella de manera segura y efectiva.
	 * La documentación generada a partir de esta configuración proporcionará una guía clara sobre cómo autenticarse y qué esperar de la API, mejorando la experiencia del desarrollador y facilitando la integración con otros sistemas.
	 * Nota: Asegúrate de que esta configuración esté alineada con la implementación de seguridad en tu aplicación para garantizar que la documentación refleje correctamente los requisitos de autenticación.
	 * Además, puedes personalizar aún más la configuración de OpenAPI para incluir detalles adicionales, como servidores, etiquetas, o ejemplos de solicitudes y respuestas, según las necesidades de tu API.
	 * En resumen, esta configuración de OpenAPI es un paso crucial para proporcionar una documentación clara y útil para los consumidores de tu API REST, especialmente en lo que respecta a la autenticación y seguridad.
	 **/
    @Bean
    OpenAPI customOpenAPI() {
        return new OpenAPI()
        		.addSecurityItem(new SecurityRequirement().addList("bearer-key")) // Agregar el esquema de seguridad a la configuración de OpenAPI de forma global para que se aplique a todos los endpoints protegidos
            .components(new Components()
                .addSecuritySchemes("bearer-key",
                    new SecurityScheme()
                        .type(SecurityScheme.Type.HTTP)
                        .scheme("bearer")
                        .bearerFormat("JWT")))
            .info(new Info()
                .title("Hub Deportivo API")
                .version("1.0")
                .description("Sistema de gestión de ligas con Java 25 y WebFlux"));
    }
}
