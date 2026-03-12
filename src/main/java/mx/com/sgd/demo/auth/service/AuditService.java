package mx.com.sgd.demo.auth.service;

import java.time.Instant;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.ReactiveMongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import mx.com.sgd.demo.auth.model.SecurityAudit;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Servicio para registrar eventos de auditoría relacionados con la seguridad.
 * Permite almacenar eventos como inicios de sesión, intentos fallidos, cambios de contraseña, etc.
 * Utiliza ReactiveMongoTemplate para guardar los registros de auditoría en MongoDB de forma reactiva.
 */
@Service
@RequiredArgsConstructor
public class AuditService {

	// Inyectamos ReactiveMongoTemplate para interactuar con MongoDB de forma reactiva
	private final ReactiveMongoTemplate mongoTemplate;
	
	/**
	 * Registra un evento de auditoría en la base de datos.
	 *
	 * @param evento El tipo de evento (e.g., "LOGIN_SUCCESS", "LOGIN_FAILURE", "PASSWORD_CHANGE").
	 * @param email El correo electrónico del usuario asociado al evento.
	 * @param ip La dirección IP desde la cual se originó el evento.
	 * @param tenantId El ID del tenant (liga) al que pertenece el usuario.
	 * @param detalles Información adicional o contexto relevante para el evento.
	 * @return Un Mono que completa cuando el evento ha sido registrado en la base de datos.
	 */
	public Mono<Void> registrarEvento(String evento, String email, String ip, String tenantId, String detalles) {
		
		SecurityAudit audit = new SecurityAudit(
			null, // ID generado por MongoDB
			evento,
			email,
			ip,
			tenantId,
			Instant.now(),
			detalles
		);
		
		return mongoTemplate.save(audit).then();
	}
	
	/**
	 * Obtiene los registros de auditoría de seguridad de forma paginada.
	 *
	 * @param page El número de página (0-indexado).
	 * @param size El tamaño de la página (número de registros por página).
	 * @return Un Flux que emite los registros de auditoría correspondientes a la página solicitada, ordenados por fecha descendente.
	 * */
	public Flux<SecurityAudit> obtenerLogsPaginados(int page, int size) {
	    Query query = new Query().with(PageRequest.of(page, size, Sort.by("timestamp").descending()));
	    return mongoTemplate.find(query, SecurityAudit.class);
	}

	/**
	 * Obtiene los eventos de auditoría que contienen "FAILED" en el campo "evento".
	 *
	 * @return Un Flux que emite los registros de auditoría que coinciden con el criterio de búsqueda.
	 */
	public Flux<SecurityAudit> obtenerEventosFallidos() {
	    Query query = new Query(Criteria.where("evento").regex(".*FAILED.*"));
	    return mongoTemplate.find(query, SecurityAudit.class);
	}
}
