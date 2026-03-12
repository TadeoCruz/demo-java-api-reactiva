package mx.com.sgd.demo.auth.model;

import java.time.Instant;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.Data;

@Data
@Document(collection = "refresh_tokens")
public class RefreshToken {

	@Id
	private String id;
	
	@Indexed(unique = true)
	private String token;
	
	private String userId;
	
	private Instant expiryDate;
	
	private String tenantId; // Vinculamos el token aL recurso del tenant para mayor control
}
