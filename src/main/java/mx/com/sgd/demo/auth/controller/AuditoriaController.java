package mx.com.sgd.demo.auth.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import mx.com.sgd.demo.auth.model.SecurityAudit;
import mx.com.sgd.demo.auth.service.AuditService;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/api/admin/audit")
@Tag(name = "Auditoría", description = "Visualización de logs de seguridad para ADMIN")
public class AuditoriaController {

	
	private final AuditService auditService;

    public AuditoriaController(AuditService auditService) {
        this.auditService = auditService;
    }

    @GetMapping("/logs")
    @Operation(summary = "Listar eventos de seguridad")
    @PreAuthorize("hasRole('ROOT')") // Solo el dueño del sistema ve esto
    public Flux<SecurityAudit> listarLogs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return auditService.obtenerLogsPaginados(page, size);
    }

    @GetMapping("/logs/error")
    @Operation(summary = "Ver solo intentos fallidos")
    @PreAuthorize("hasRole('ADMIN')") // Solo ADMIN ve esto
    public Flux<SecurityAudit> verErrores() {
        return auditService.obtenerEventosFallidos();
    }
    
    
}
