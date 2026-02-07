package com.carrental;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import com.carrental.service.PropertyService;

/**
 * Główna klasa aplikacji Spring Boot.
 * System wypożyczania samochodów.
 * 
 * Zespół projektowy:
 * - Bartek: Backend Core, Baza Danych, WebSocket
 * - Adam: Kontrolery REST, Security, Swagger
 * - Daniel: Profile Spring, Logi, Zewnętrzne API
 */
@SpringBootApplication
public class CarRentalApplication {
    
    private static final Logger logger = LogManager.getLogger(CarRentalApplication.class);
    
    public static void main(String[] args) {
        logger.info("========================================");
        logger.info("URUCHAMIANIE APLIKACJI CAR RENTAL SYSTEM");
        logger.info("========================================");
        
        SpringApplication.run(CarRentalApplication.class, args);
        
        logger.info("========================================");
        logger.info("APLIKACJA URUCHOMIONA POMYŚLNIE");
        logger.info("========================================");
    }
    
    /**
     * CommandLineRunner wykonywany po starcie aplikacji
     */
    @Bean
    public CommandLineRunner initApp(PropertyService propertyService) {
        return args -> {
            logger.info("Inicjalizacja aplikacji...");
            
            // Wyświetl właściwości aplikacji
            propertyService.logApplicationProperties();
            
            logger.info("Aplikacja gotowa do użycia!");
            logger.info("Dokumentacja API: http://localhost:8080/swagger-ui.html");
            logger.info("H2 Console (dev): http://localhost:8080/h2-console");
            // logger.info("WebSocket Endpoint: ws://localhost:8080/ws");
        };
    }
}