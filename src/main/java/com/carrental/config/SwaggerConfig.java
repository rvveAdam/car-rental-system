package com.carrental.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;

/**
 * Konfiguracja Swagger/OpenAPI dla dokumentacji API.
 * Autor: Adam
 */
@Configuration
public class SwaggerConfig {
    
    @Bean
    public OpenAPI carRentalOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Car Rental System API")
                        .description("RESTful API dla systemu wypożyczania samochodów")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Zespół projektowy")
                                .email("kontakt@carrental.pl")
                                .url("https://carrental.pl"))
                        .license(new License()
                                .name("MIT License")
                                .url("https://opensource.org/licenses/MIT")));
    }
}