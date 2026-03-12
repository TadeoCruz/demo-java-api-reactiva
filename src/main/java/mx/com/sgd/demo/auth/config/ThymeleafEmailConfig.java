package mx.com.sgd.demo.auth.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.thymeleaf.spring6.SpringTemplateEngine;
import org.thymeleaf.templatemode.TemplateMode;
import org.thymeleaf.templateresolver.ClassLoaderTemplateResolver;

@Configuration
public class ThymeleafEmailConfig {

	@Bean
	ClassLoaderTemplateResolver emailTemplateResolver() {
		
	    ClassLoaderTemplateResolver emailTemplateResolver = new ClassLoaderTemplateResolver();
	    
	    emailTemplateResolver.setPrefix("templates/email");
	    emailTemplateResolver.setSuffix(".html");
	    emailTemplateResolver.setTemplateMode(TemplateMode.HTML);
	    emailTemplateResolver.setCharacterEncoding("UTF-8");
	    emailTemplateResolver.setOrder(1);
	    emailTemplateResolver.setCheckExistence(true);
	    emailTemplateResolver.setCacheable(false); // Deshabilitar cache para desarrollo, habilitar en producción
	    
	    return emailTemplateResolver;
	}
	
	@Bean
    SpringTemplateEngine emailTemplateEngine() {
        SpringTemplateEngine engine = new SpringTemplateEngine();
        engine.setTemplateResolver(emailTemplateResolver());
        return engine;
    }
	
}
