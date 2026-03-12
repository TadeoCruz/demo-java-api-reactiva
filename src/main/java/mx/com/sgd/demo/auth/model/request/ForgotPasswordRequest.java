package mx.com.sgd.demo.auth.model.request;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * DTO para la solicitud de recuperación de contraseña. Contiene el correo electrónico del usuario que ha olvidado su contraseña.
 */
@io.swagger.v3.oas.annotations.media.Schema(description = "Datos necesarios para solicitar la recuperación de contraseña. Incluye el correo electrónico del usuario.")
public record ForgotPasswordRequest(
		
		@Schema(description = "Email del usuario que ha olvidado su contraseña. Debe ser un formato válido.", requiredMode = Schema.RequiredMode.REQUIRED)
 	    @jakarta.validation.constraints.NotBlank(message = "El email no puede estar vacío")
 	    @jakarta.validation.constraints.Email(message = "Debe proporcionar un formato de email válido")
		String email) {}
