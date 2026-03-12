/**
 * 
 */
package mx.com.sgd.demo.auth.model.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * DTO para recibir los datos de login desde el frontend. Incluye validaciones para email y contraseña.
 */
@Schema(description = "Datos necesarios para iniciar sesión. El email debe ser válido y la contraseña debe tener al menos 8 caracteres.")
public record LoginRequest(
		
		@Schema(description = "Email del usuario. Debe ser un formato válido.", requiredMode = Schema.RequiredMode.REQUIRED)
	    @NotBlank(message = "El email no puede estar vacío")
	    @Email(message = "Debe proporcionar un formato de email válido")
	    String email,

	    @Schema(description = "Contraseña del usuario. Debe tener al menos 8 caracteres.", requiredMode = Schema.RequiredMode.REQUIRED)
	    @NotBlank(message = "La contraseña es obligatoria")
	    @Size(min = 8, message = "La contraseña debe tener al menos 8 caracteres")
	    String password
	) {}