/**
 * 
 */
package mx.com.sgd.demo.auth.model.response;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * DTO para enviar el nuevo accessToken y refreshToken al frontend después de un refresh exitoso.
 * Incluye el accessToken, refreshToken y el tokenType (Bearer).
 */
@Schema(description = "Respuesta para la renovación de tokens JWT, incluyendo el nuevo accessToken, refreshToken y el tipo de token (Bearer).")
public record TokenRefreshResponse(
		
		@Schema(description = "El nuevo token de acceso JWT para las peticiones autenticadas (15 min)", example = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...")
	    String accessToken,
	    
	    @Schema(description = "El nuevo token de actualización para renovar sesión (7 días)", example = "d290f1ee-6c54-4b01-90e6-d701748f0851")
	    String refreshToken,
	    
	    @Schema(description = "El tipo de token, generalmente 'Bearer'", example = "Bearer")
	    String tokenType
	) {
	    // Constructor compacto para asignar "Bearer" por defecto
	    public TokenRefreshResponse(String accessToken, String refreshToken) {
	        this(accessToken, refreshToken, "Bearer");
	    }
	}