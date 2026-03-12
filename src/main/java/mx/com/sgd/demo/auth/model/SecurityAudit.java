package mx.com.sgd.demo.auth.model;

import java.time.Instant;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * Registro de auditoría para eventos de seguridad.
 * Cada vez que ocurre un evento relevante (login exitoso, intento fallido, solicitud de recuperación de contraseña),
 * se crea un registro con detalles como el tipo de evento, el usuario involucrado, la IP de origen, y la marca de tiempo.
 * Esto es crucial para monitorear la seguridad, detectar patrones sospechosos y cumplir con requisitos de auditoría.
 */
@Document(collection = "audit_logs")
public record SecurityAudit(
    @Id String id,
    String evento,      // "LOGIN_SUCCESS", "LOGIN_FAILED", "PWD_RESET_REQ"
    String email,
    String ip,
    String tenantId,    // Vital para saber a qué tenant pertenece el evento en un entorno multi-tenant
    Instant timestamp,
    String detalles
) {}
