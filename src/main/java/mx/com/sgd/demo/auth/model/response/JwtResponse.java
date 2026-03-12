package mx.com.sgd.demo.auth.model.response;

import java.util.Set;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * DTO para enviar el JWT y la información del usuario al frontend después de un login exitoso.
 * Incluye el accessToken, refreshToken, email, nombre, roles, tenantId y equipoId (si aplica).
 */
@Schema(description = "Respuesta para el login exitoso, incluyendo el JWT, refreshToken y la información del usuario (email, nombre, roles, tenantId y equipoId).")
public record JwtResponse(
	
		@Schema(description = "El token de acceso JWT para las peticiones autenticadas (15 min)", example = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...")
	String accessToken,  // El JWT para las peticiones (15 min)
	
	@Schema(description = "El token de actualización para renovar sesión (7 días)", example = "d290f1ee-6c54-4b01-90e6-d701748f0851")
    String refreshToken, // El token para renovar sesión (7 días)
    
    @Schema(description = "El email del usuario autenticado, usado como identificador único")
    String email,        // Identificador del usuario
    
    @Schema(description = "El nombre del usuario, para mostrar en el dashboard", example = "Juan Pérez")
    String nombre,       // Para mostrar "¡Hola, [Nombre]!" en el dashboard
    
    @Schema(description = "Lista de roles del usuario (Root, Presidente, etc.)", example = "[\"PRESIDENTE\", \"CAPITAN\"]")
    Set<String> roles,   // Lista de roles (Root, Presidente, etc.)
    
    @Schema(description = "ID de la Liga activa (X-Tenant-ID)", example = "liga-12345")
    String tenantId
) {}