package mx.com.sgd.demo.auth.config.security;

/**
 * Clase que representa la información del usuario que se incluirá en el token
 * JWT. Contiene campos como el nombre de usuario, correo electrónico, roles y
 * otros datos relevantes para la autenticación y autorización. Esta clase se
 * utiliza para encapsular la información del usuario que se codificará en el
 * token JWT y se decodificará al validar el token en las solicitudes entrantes.
 */
public record JwtUsuario(String usuario, String email, String password, String nombre, String tenantId, String[] roles) {

	/**
	 * Constructor secundario que permite crear un JwtUsuario sin necesidad de proporcionar la contraseña y el nombre.
	 * Esto es útil para casos donde solo se necesita la información básica del usuario para generar el token JWT, como en el proceso de autenticación.
	 *
	 * @param usuario   El nombre de usuario del usuario.
	 * @param email     El correo electrónico del usuario.
	 * @param tenantId  El ID del tenant al que pertenece el usuario (para multi-tenancy).
	 * @param roles     Un arreglo de roles asociados al usuario, que se incluirán en el token JWT para la autorización.
	 */
	public JwtUsuario(String usuario, String email, String tenantId, String[] roles) {
		this(usuario, email, null, null, tenantId, roles);
	}
}
