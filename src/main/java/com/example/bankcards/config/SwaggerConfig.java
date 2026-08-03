package com.example.bankcards.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI openAPIDescription() {
        Contact contact = new Contact()
                .name("Nikita")
                .email("Hollowflk@gmail.com");

        Info info = new Info()
                .title("REST API по управлению банковскими картами")
                .version("1.0")
                .contact(contact);


        return new OpenAPI()
                .info(info);
    }
}
