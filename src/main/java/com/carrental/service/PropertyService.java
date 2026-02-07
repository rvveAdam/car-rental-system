package com.carrental.service;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Serwis do odczytu właściwości z pliku properties.
 * Demonstruje użycie @Value do wstrzykiwania konfiguracji.
 * Autor: Daniel
 */
@Service
public class PropertyService {
    
    private static final Logger logger = LogManager.getLogger(PropertyService.class);
    
    @Value("${app.company.name}")
    private String companyName;
    
    @Value("${app.company.email}")
    private String companyEmail;
    
    @Value("${app.max.rental.days}")
    private int maxRentalDays;
    
    @Value("${app.min.customer.age}")
    private int minCustomerAge;
    
    @Value("${spring.profiles.active:default}")
    private String activeProfile;
    
    /**
     * Zwraca nazwę firmy z konfiguracji
     */
    public String getCompanyName() {
        logger.debug("Pobieranie nazwy firmy z properties");
        return companyName;
    }
    
    /**
     * Zwraca email firmy z konfiguracji
     */
    public String getCompanyEmail() {
        return companyEmail;
    }
    
    /**
     * Zwraca maksymalny okres wypożyczenia
     */
    public int getMaxRentalDays() {
        return maxRentalDays;
    }
    
    /**
     * Zwraca minimalny wiek klienta
     */
    public int getMinCustomerAge() {
        return minCustomerAge;
    }
    
    /**
     * Zwraca aktywny profil aplikacji
     */
    public String getActiveProfile() {
        logger.info("Aktywny profil Spring: {}", activeProfile);
        return activeProfile;
    }
    
    /**
     * Loguje wszystkie właściwości przy starcie aplikacji
     */
    public void logApplicationProperties() {
        logger.info("========================================");
        logger.info("WŁAŚCIWOŚCI APLIKACJI");
        logger.info("========================================");
        logger.info("Nazwa firmy: {}", companyName);
        logger.info("Email firmy: {}", companyEmail);
        logger.info("Maksymalny okres wypożyczenia: {} dni", maxRentalDays);
        logger.info("Minimalny wiek klienta: {} lat", minCustomerAge);
        logger.info("Aktywny profil: {}", activeProfile);
        logger.info("========================================");
    }
}