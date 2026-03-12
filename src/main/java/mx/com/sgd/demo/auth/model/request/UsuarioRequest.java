package mx.com.sgd.demo.auth.model.request;

import java.util.Set;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Schema(description = "Modelo de solicitud para la creación o actualización de un usuario, incluyendo campos como usuario, nombre, email, password, roles, tenantId, equipoId y fotoPerfil.")
public record UsuarioRequest(
		
		@Schema(description = "Nombre de usuario único para el nuevo usuario", example = "jdoe")
		@Pattern(regexp = "^[a-zA-Z0-9._-]+$", message = "El nombre de usuario solo puede contener letras, números, puntos, guiones bajos y guiones")
		String usuario, 
		
		@Schema(description = "Nombre completo del usuario", example = "John Doe")
		@Pattern(regexp = "^[a-zA-ZáéíóúÁÉÍÓÚ" + "üÜñÑ\\s]+$", message = "El nombre solo puede contener letras, espacios y caracteres acentuados")
		String nombre,
		
		@Schema(description = "Correo electrónico del usuario", example = "user@example.com.mx")
		@Email(message = "El correo electrónico debe ser válido y seguir el formato estándar")
		String email, 
		
		@Schema(description = "Contraseña del usuario", example = "P@ssw0rd")
		@Size(min = 8, message = "La contraseña debe tener al menos 8 caracteres")
		@Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]+$", 
		         message = "La contraseña debe contener al menos una letra mayúscula, una letra minúscula, un número y un carácter especial")
		String password,
		
		@Schema(description = "Conjunto de roles asignados al usuario, que determinan sus permisos y acceso dentro de la aplicación. Ejemplos: ROLE_ROOT, ROLE_PRESIDENTE, ROLE_3, ROLE_1, ROLE_2", example = "[\"ROLE_PRESIDENTE\", \"ROLE_1\"]")
		@Size(min = 1, message = "El usuario debe tener al menos un rol asignado")
		Set<String> roles,

		@Schema(description = "Identificador del tenant al que pertenece el usuario, utilizado para manejar la multi-tenancy en la aplicación", example = "tenant123")
		String tenantId,
		
		@Schema(description = "URL o ruta de la foto de perfil del usuario, utilizada para mostrar la imagen del usuario en la aplicación", example = "https://example.com/images/jdoe.jpg")
		String fotoPerfil
		
		) {

}
