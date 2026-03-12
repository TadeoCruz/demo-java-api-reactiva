/**
 * 
 */
package mx.com.sgd.demo.auth.config.security;

import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;

/**
 * Componente responsable de generar y validar tokens JWT utilizando la biblioteca JJWT 0.12.x.
 */
@Component
public class JwtProvider {

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expiration:3600000}") // 1 hora en milisegundos, con valor por defecto si no se configura
    private long expiration;

    private SecretKey key;

    @PostConstruct
    public void init() {
        // En la nueva versión, Keys.hmacShaKeyFor es la forma estándar
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * Genera el token usando el nuevo patrón Builder de JJWT 0.12.x
     */
    public String createToken(JwtUsuario usuario) {
        Date now = new Date();
        Date validity = new Date(now.getTime() + expiration);

        return Jwts.builder()
                .subject(usuario.email())
                // Los claims ahora se pueden pasar directamente o uno a uno
                .claim("usuario", usuario.usuario()) // Nombre de usuario
                .claim("roles", usuario.roles())
                .claim("tid", usuario.tenantId()) // Multi-tenancy ID
                .issuedAt(now)
                .expiration(validity)
                // En 0.12.x, signWith detecta automáticamente el algoritmo según la llave
                .signWith(key) 
                .compact();
    }
    
	/**
	 * Crea un objeto Authentication a partir del token JWT, extrayendo los
	 * claims y roles para construir el principal y las autoridades.
	 */
	public Authentication getAuthentication(String token) {
	    // 1. Extraemos los Claims (el cuerpo del token)
	    Claims claims = getClaims(token);

	    // 2. Extraemos los roles que guardamos al momento del login
	    // Usamos la sintaxis de Java 21+ para el mapeo
	    @SuppressWarnings("unchecked")
	    List<String> roles = claims.get("roles", List.class);

	    List<SimpleGrantedAuthority> authorities = roles.stream()
	            .map(SimpleGrantedAuthority::new)
	            .toList();

	    // 3. Creamos un principal (el usuario autenticado)
	    // Usamos el email como identificador principal
	    User principal = new User(claims.getSubject(), "", authorities);

	    // 4. Retornamos el token de autenticación que Spring Security usará en el ContextHolder
	    return new UsernamePasswordAuthenticationToken(principal, token, authorities);
	}

    /**
     * Parsea y valida el token con el nuevo JwtParserBuilder
     */
    public Claims getClaims(String token) {
        return Jwts.parser()
                .verifyWith(key) // .setSigningKey ahora es .verifyWith
                .build()
                .parseSignedClaims(token) // .parseClaimsJws ahora es .parseSignedClaims
                .getPayload(); // .getBody() ahora es .getPayload()
    }

    /**
	 * Valida el token JWT utilizando el nuevo JwtParserBuilder de JJWT 0.12.x.
	 * Maneja excepciones específicas para firmas inválidas, tokens expirados o malformados.
	 */
    public boolean validateToken(String token) {
        try {
            Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token);
            return true;
        } catch (Exception e) {
            // Manejo de firmas inválidas, tokens expirados o malformados
            return false;
        }
    }
}
