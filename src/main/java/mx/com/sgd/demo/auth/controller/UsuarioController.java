package mx.com.sgd.demo.auth.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import mx.com.sgd.demo.auth.model.request.UsuarioRequest;
import mx.com.sgd.demo.auth.model.response.UsuarioResponse;
import mx.com.sgd.demo.auth.service.UsuarioService;
import reactor.core.publisher.Mono;

@Schema(description = "Controlador para manejar la gestión de usuarios, incluyendo registro y desactivación de cuentas.")
@Tag(name = "Gestión de Usuarios", description = "Endpoints relacionados con la creación, actualización y desactivación de cuentas de usuario.")
@RestController
@RequestMapping("/api/usuarios")
@AllArgsConstructor
public class UsuarioController {

	private final UsuarioService usuarioService;

	@Schema(description = "Endpoint para registrar un nuevo usuario. Recibe un UsuarioRequest con la información del nuevo usuario y devuelve un UsuarioResponse con los detalles del usuario registrado.")
	@PostMapping("/registrar")
	public Mono<ResponseEntity<UsuarioResponse>> registrarUsuario(UsuarioRequest nuevoUsuario, String passwordPlano) {

		return usuarioService.registrarUsuario(nuevoUsuario).map(usr -> ResponseEntity.status(201).body(usr));

	}

	@Schema(description = "Endpoint para desactivar un usuario existente. Recibe un UsuarioRequest con la información del usuario a desactivar y devuelve un UsuarioResponse con los detalles del usuario desactivado.")
	@PostMapping("/desactivar")
	public Mono<ResponseEntity<UsuarioResponse>> desactivarUsuario(UsuarioRequest usuario) {

		return usuarioService.desactivarUsuario(usuario.usuario()).map(usr -> ResponseEntity.ok(usr));

	}

}
