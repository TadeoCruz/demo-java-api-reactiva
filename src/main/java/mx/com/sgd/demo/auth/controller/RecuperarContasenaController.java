package mx.com.sgd.demo.auth.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import mx.com.sgd.demo.auth.model.request.ForgotPasswordRequest;
import mx.com.sgd.demo.auth.model.request.ResetPasswordRequest;
import mx.com.sgd.demo.auth.service.PasswordRecoveryService;
import reactor.core.publisher.Mono;

@Tag(name = "Recuperación de Acceso", description = "Endpoints para gestionar contraseñas olvidadas")
@RestController
@RequestMapping("/api/auth")
public class RecuperarContasenaController {

	private final PasswordRecoveryService recoveryService;

    public RecuperarContasenaController(PasswordRecoveryService recoveryService) {
        this.recoveryService = recoveryService;
    }

    @PostMapping("/forgot-password")
    @Operation(summary = "Solicitar recuperación", description = "Envía un token al correo si este existe.")
    public Mono<String> forgotPassword(@RequestBody ForgotPasswordRequest request) {
        return recoveryService.solicitarRecuperacion(request.email())
            // Respondemos con un mensaje genérico por seguridad
            .thenReturn("Si el correo electrónico está registrado, recibirás un enlace de recuperación en unos minutos.");
    }

    @PostMapping("/reset-password")
    @Operation(summary = "Establecer nueva contraseña", description = "Valida el token y actualiza la contraseña.")
    public Mono<String> resetPassword(@RequestBody ResetPasswordRequest request) {
        // Validación básica de coincidencia
        if (!request.newPassword().equals(request.confirmPassword())) {
            return Mono.error(new RuntimeException("Las contraseñas no coinciden"));
        }

        return recoveryService.resetearPassword(request.token(), request.newPassword())
            .thenReturn("Contraseña actualizada con éxito. Ya puedes iniciar sesión.");
    }
    
}
