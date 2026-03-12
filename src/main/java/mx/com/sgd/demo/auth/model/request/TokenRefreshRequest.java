package mx.com.sgd.demo.auth.model.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Datos necesarios para renovar el token de acceso usando un Refresh Token. El refreshToken es obligatorio.")
public record TokenRefreshRequest(
		
		@Schema(description = "Refresh Token obtenido durante el login. Es obligatorio para renovar el access token.", requiredMode = Schema.RequiredMode.REQUIRED)
		@NotBlank(message = "El Refresh Token es obligatorio")
	    String refreshToken) {

}
