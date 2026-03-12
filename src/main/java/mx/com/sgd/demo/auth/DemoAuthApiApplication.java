package mx.com.sgd.demo.auth;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.mongodb.repository.config.EnableReactiveMongoRepositories;

@SpringBootApplication
@ComponentScan(basePackages = {"mx.com.sgd.futbol.auth"})
@EnableReactiveMongoRepositories(basePackages = "mx.com.sgd.futbol.auth.repository")
public class DemoAuthApiApplication {

	public static void main(String[] args) {
		SpringApplication.run(DemoAuthApiApplication.class, args);
	}

}
