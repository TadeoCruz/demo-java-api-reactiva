/**
 * 
 */
package mx.com.sgd.demo.auth.config;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;

import io.github.bucket4j.Bucket;
import io.jsonwebtoken.Claims;
import lombok.extern.log4j.Log4j2;
import mx.com.sgd.demo.auth.config.security.JwtProvider;
import reactor.core.publisher.Mono;

/**
 * Filtro de autenticación que intercepta las solicitudes entrantes para validar el token JWT.
 * Si el token es válido, se extrae la información del usuario y se establece en el contexto de seguridad.
 * Además, se maneja la multi-tenancy extrayendo el tenantId del token.
 */
@Configuration
@Log4j2
public class JwtAuthenticationFilter implements WebFilter {

	/** Mapa para almacenar los buckets de rate limiting por IP. Esto permite limitar la cantidad de solicitudes que un usuario puede hacer en un período de tiempo determinado, protegiendo así la aplicación contra ataques de denegación de servicio (DoS) y abusos. */
	
	private final Map<String, Bucket> buckets = new ConcurrentHashMap<>();
	/**
	 * Componente responsable de validar el token JWT en cada solicitud entrante.
	 * Si el token es válido, se extrae la información del usuario y se establece en el contexto de seguridad.
	 * Además, se extrae el tenantId para manejar la multi-tenancy en la aplicación.
	 */
	private final JwtProvider jwtProvider;

    public JwtAuthenticationFilter(JwtProvider jwtProvider) {
        this.jwtProvider = jwtProvider;
    }
    
	@Override
	public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
		
		
		
		String path = exchange.getRequest().getPath().value();

        // EXCLUSIONES: No aplicar Rate Limit a Swagger ni Actuator
        if (path.startsWith("/swagger-ui") || 
            path.startsWith("/v3/api-docs") || 
            path.startsWith("/actuator") ||
            path.startsWith("/webjars")) {
            return chain.filter(exchange);
        }
        
     // Obtenemos la dirección IP del cliente desde la solicitud. Esto se utiliza para aplicar el rate limiting por IP.
     	String ip = this.getClientIp(exchange.getRequest());
		
		log.info("Procesando solicitud desde IP: {}", ip);
		
		// Obtenemos o creamos un bucket para la IP del cliente. Esto nos permite aplicar un límite de solicitudes por IP.
		Bucket bucket = buckets.computeIfAbsent(ip, _ -> crearNuevoBucket());
		
		// Si el bucket permite consumir una solicitud, procesamos la autenticación. De lo contrario, respondemos con un error 429 Too Many Requests.
		if( bucket.tryConsume(1) ) {
			return Mono.defer(() -> procesarAutenticacion(exchange, chain));
		} else {
			exchange.getResponse().setStatusCode(org.springframework.http.HttpStatus.TOO_MANY_REQUESTS);
			// Indica que el cliente debe esperar 60 segundos antes de intentar nuevamente
            exchange.getResponse().getHeaders().add("Retry-After", "60"); 
			return exchange.getResponse().setComplete();
		}
		
	}
	
	/** Método para procesar la autenticación de la solicitud. Se extrae el token JWT, 
	 * se valida y se establece el contexto de seguridad si es válido. */
	private Mono<Void> procesarAutenticacion(ServerWebExchange exchange, WebFilterChain chain) {

		String token = recuperarToken(exchange.getRequest());

		if (token != null && jwtProvider.validateToken(token)) {
			
			// Extraemos el tenantId del token para manejar la multi-tenancy
			Claims claims = jwtProvider.getClaims(token);
			String tenantId = claims.get("tid", String.class);

			// Obtenemos la autenticación del token para establecerla en el contexto de seguridad
			Authentication authentication = jwtProvider.getAuthentication(token);

			// Almacenamos la autenticación y el tenantId en el contexto reactivo para que esté disponible en toda la cadena de procesamiento de la solicitud
			return chain.filter(exchange)
					.contextWrite(ctx -> ctx.put("authentication", authentication).put("tenantId", tenantId))
					.contextWrite(ReactiveSecurityContextHolder.withAuthentication(authentication));

		}

		return chain.filter(exchange);
	}

	/** Método para crear un nuevo bucket de rate limiting para un usuario específico.
	 * En esta implementacion, se permite un máximo de 5 solicitudes por minuto por usuario.
	 * Puedes ajustar la capacidad y el período de refill según tus necesidades.
	 */
	private Bucket crearNuevoBucket() {
		return Bucket.builder()
				.addLimit( limit -> limit.capacity(5).refillGreedy(5, Duration.ofMinutes(1))) // Permite 5 solicitudes por minuto
				.build();
	}
	
	/**
	 * Método para extraer el token JWT del encabezado Authorization de la solicitud.
	 * Se espera que el token esté en formato "Bearer
	 * <token>". Si el encabezado no está presente o no tiene el formato correcto, se devuelve null.
	 * @param request La solicitud HTTP entrante.
	 */
	private String recuperarToken(ServerHttpRequest request) {
        
		String bearerToken = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        
        return null;
    }
	
	/** Método para obtener la dirección IP del cliente desde la solicitud HTTP. Este método verifica varias cabeceras comunes que los balanceadores de carga y proxies suelen usar para transmitir la IP original del cliente, como "X-Forwarded-For". Si no se encuentra ninguna cabecera válida, se obtiene la IP directamente de la conexión remota. Esto es importante para aplicar correctamente el rate limiting por IP, especialmente en entornos donde las solicitudes pueden pasar a través de proxies o balanceadores de carga.
	 * @param request La solicitud HTTP entrante.
	 * @return La dirección IP del cliente o "IP_DESCONOCIDA" si no se puede determinar.
	 */
	private String getClientIp(ServerHttpRequest request) {
	    // Lista de cabeceras comunes que los balanceadores suelen usar
	    String[] headerNames = {
	        "X-Forwarded-For",
	        "Proxy-Client-IP",
	        "WL-Proxy-Client-IP",
	        "HTTP_X_FORWARDED_FOR",
	        "HTTP_X_FORWARDED",
	        "HTTP_X_CLUSTER_CLIENT_IP",
	        "HTTP_CLIENT_IP",
	        "HTTP_FORWARDED_FOR",
	        "HTTP_FORWARDED",
	        "HTTP_VIA",
	        "REMOTE_ADDR"
	    };

	    for (String header : headerNames) {
	        String ipList = request.getHeaders().getFirst(header);
	        if (ipList != null && !ipList.isEmpty() && !"unknown".equalsIgnoreCase(ipList)) {
	            // X-Forwarded-For puede traer una lista (IP1, IP2, IP3). 
	            // La primera IP es siempre la del cliente original.
	            return ipList.split(",")[0].trim();
	        }
	    }

	    return request.getRemoteAddress() != null 
	           ? request.getRemoteAddress().getAddress().getHostAddress() 
	           : "IP_DESCONOCIDA";
	}

}
