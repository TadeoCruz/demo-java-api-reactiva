package mx.com.sgd.demo.auth.model;

import java.time.Instant;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "password_tokens")
public class PasswordResetToken {

	@Id
    private String id;
    
    private String email;
    
    private String token;
    
    private Instant expiryDate;
    
	public PasswordResetToken(String email, String token, Instant expiryDate) {
		this.email = email;
		this.token = token;
		this.expiryDate = expiryDate;
	}
}
