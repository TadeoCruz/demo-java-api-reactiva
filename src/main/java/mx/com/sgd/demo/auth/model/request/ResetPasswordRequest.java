package mx.com.sgd.demo.auth.model.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * DTO para la solicitud de restablecimiento de contraseña. Contiene el token de recuperación, la nueva contraseña y su confirmación.
 * Este DTO se utiliza para validar que el token es válido y que las contraseñas coinciden antes de actualizar la contraseña del usuario.
 */
@Schema(description = "Datos necesarios para restablecer la contraseña. Incluye el token de recuperación, la nueva contraseña y su confirmación.")
public record ResetPasswordRequest(
		
		@Schema(description = "Token de recuperación enviado al correo del usuario. Es obligatorio para restablecer la contraseña.", requiredMode = Schema.RequiredMode.REQUIRED)
	    String token, 
	    
	    @Schema(description = "Nueva contraseña que el usuario desea establecer. Debe tener al menos 8 caracteres.", requiredMode = Schema.RequiredMode.REQUIRED)
	    @Size(min = 8, message = "La nueva contraseña debe tener al menos 8 caracteres")
		@Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$", 
		         message = "La nueva contraseña debe contener al menos una letra mayúscula, una letra minúscula, un número y un carácter especial")
		String newPassword, 
	    
	    @Schema(description = "Confirmación de la nueva contraseña. Debe coincidir con newPassword.", requiredMode = Schema.RequiredMode.REQUIRED)
	    String confirmPassword
	) {}

