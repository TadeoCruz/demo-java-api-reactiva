package mx.com.sgd.demo.auth.model.response;

import java.util.Set;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Respuesta que contiene la información detallada de un usuario, incluyendo su identificador, nombre de usuario, email, nombre completo, tenant (liga), roles asignados, equipo asociado (si es capitán) y URL de su foto de perfil.")
public record UsuarioResponse(
		
		@Schema(description = "Identificador único del usuario en la base de datos")
	    String id,
	    
	    @Schema(description = "Nombre de usuario único para autenticación")
		String usuario,
		
		@Schema(description = "Correo electrónico del usuario")
	    String email,
	    
	    @Schema(description = "Nombre completo del usuario")
	    String nombre,
	    
	    @Schema(description = "Identificador del tenant (liga) al que pertenece el usuario")
	    // El "Tenant" (Liga)
	    String tenantId,
	    
	    @Schema(description = "Conjunto de roles asignados al usuario, que determinan sus permisos y acceso dentro de la aplicación. Ejemplos: ROLE_ROOT, ROLE_PRESIDENTE, ROLE_CAPITAN_ARBITROS, ROLE_ARBITRO, ROLE_CAPITAN")
	    // Roles: ["ROLE_ROOT", "ROLE_PRESIDENTE", "ROLE_CAPITAN_ARBITROS", "ROLE_ARBITRO", "ROLE_CAPITAN"]
	    Set<String> roles,
	    
	    @Schema(description = "URL de la foto de perfil del usuario, que puede ser utilizada para mostrar su imagen en la interfaz de usuario. Este campo es opcional y puede estar vacío si el usuario no ha proporcionado una foto de perfil.")
	    String fotoPerfil // URL de la foto de perfil (opcional)
		
		) {

}
