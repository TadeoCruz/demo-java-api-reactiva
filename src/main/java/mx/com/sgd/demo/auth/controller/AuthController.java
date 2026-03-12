/**
 * 
 */
package mx.com.sgd.demo.auth.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ServerWebExchange;

import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import mx.com.sgd.demo.auth.model.request.LoginRequest;
import mx.com.sgd.demo.auth.model.request.TokenRefreshRequest;
import mx.com.sgd.demo.auth.model.response.JwtResponse;
import mx.com.sgd.demo.auth.service.AuthService;
import mx.com.sgd.demo.auth.service.RefreshTokenService;
import reactor.core.publisher.Mono;

@Tag(name = "Autenticación", description = "Endpoints relacionados con la autenticación de usuarios, generación y renovación de tokens JWT, y cierre de sesión.")
@RestController
@RequestMapping("/api/auth")
@AllArgsConstructor
public class AuthController {

	private final AuthService authService;
	
    private final RefreshTokenService refreshTokenService;

    // 1. Login tradicional (Email/Password)
    @Schema(description = "Endpoint para autenticación tradicional con email y contraseña. Recibe un LoginRequest con email y password, y devuelve un JwtResponse con el accessToken, refreshToken y la información del usuario.")
    @PostMapping("/login")
    public ResponseEntity<Mono<JwtResponse>> authenticateUser(@Validated @RequestBody LoginRequest loginRequest, ServerWebExchange exchange) {
    	
    	// Extraemos la IP del cliente de forma segura
        String ip = exchange.getRequest().getRemoteAddress() != null 
            ? exchange.getRequest().getRemoteAddress().getAddress().getHostAddress() 
            : "IP_DESCONOCIDA";
        
        return ResponseEntity.ok(authService.login(loginRequest.email(), loginRequest.password(), ip));
    }

    // 2. Login con Google (Recibe el idToken del frontend)
    @Schema(description = "Endpoint para autenticación con Google. Recibe un token de Google (idToken) y devuelve un JwtResponse con el accessToken, refreshToken y la información del usuario.")
    @PostMapping("/google")
    public ResponseEntity<Mono<JwtResponse>> googleLogin(@RequestBody String googleToken) {
        return ResponseEntity.ok(authService.loginWithGoogle(googleToken));
    }

    @Schema(description = "Endpoint para renovar tokens JWT. Recibe un TokenRefreshRequest con el refreshToken, y devuelve un TokenRefreshResponse con el nuevo accessToken, refreshToken y el tipo de token (Bearer).")
    // 3. Refrescar Sesión (Genera nuevo Access Token)
    @PostMapping("/refresh")
    public ResponseEntity<?> refresh(@Validated @RequestBody TokenRefreshRequest request) {
        
        return ResponseEntity.ok(refreshTokenService.refreshToken(request.refreshToken()));
    }

    @Schema(description = "Endpoint para cerrar sesión. Recibe el email del usuario y elimina el refreshToken asociado en la base de datos, invalidando la sesión")
    // 4. Logout (Elimina el Refresh Token de la DB)
    @PostMapping("/logout")
    public ResponseEntity<?> logoutUser(@RequestBody String usuario) {
        refreshTokenService.deleteByUserId(usuario);
        return ResponseEntity.ok("Sesión cerrada correctamente");
    }
}
