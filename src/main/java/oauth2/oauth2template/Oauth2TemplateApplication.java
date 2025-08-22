package oauth2.oauth2template;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;

@SpringBootApplication
@EnableWebSecurity
@ConfigurationPropertiesScan
public class Oauth2TemplateApplication {

    public static void main(String[] args) {
        SpringApplication.run(Oauth2TemplateApplication.class, args);
    }

}
