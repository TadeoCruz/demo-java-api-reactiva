package mx.com.sgd.demo.auth.model;

import java.util.Set;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.Builder;
import lombok.Data;

/**
 * Representa a un usuario dentro del sistema. Cada usuario está asociado a un tenantId específico que corresponde al recurso propio del area o negocio.
 * El campo tenantId es fundamental para la arquitectura multi-tenant, ya que permite aislar los datos de cada departamento dentro de la misma base de datos.
 * Al indexar este campo, garantizamos que las consultas que filtren por tenantId sean extremadamente rápidas, lo cual es crucial para el rendimiento de la aplicación cuando se manejan múltiples ligas con grandes cantidades de usuarios.
 */
@Document(collection = "usuarios")
@Data
@Builder
public class Usuario {
	
	@Id
    private String id;
	private String usuario; 
    private String email;
    private String password;
    private String nombre;
    
    /**
	 * El tenantId es fundamental para la arquitectura multi-tenant, 
	 * ya que permite aislar los datos de cada liga (tenant) dentro de la misma base de datos. 
	 * Al indexar este campo, garantizamos que las consultas que filtren por tenantId sean extremadamente rápidas, 
	 * lo cual es crucial para el rendimiento de la aplicación cuando se manejan múltiples ligas con grandes cantidades de usuarios.
	 * El campo clave para el aislamiento, ya que cada usuario estará asociado a un tenantId específico que corresponde a la liga a la que pertenece.
	 */
    @Indexed // Indexado para que las búsquedas por liga sean instantáneas
    private String tenantId; 
    
    // Roles: ["ROLE_ADMin", "ROLE_PRESIDENTE", "ROLE_1", "ROLE_2", "ROLE_3"]
    private Set<String> roles;
    
    private String fotoPerfil; // URL de la foto de perfil (opcional)
    
    private boolean activo; // Para desactivar cuentas sin eliminarlas

}
