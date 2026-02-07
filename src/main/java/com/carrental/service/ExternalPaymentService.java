package com.carrental.service;

import java.math.BigDecimal;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;

/**
 * Serwis komunikacji z zewnętrznym API płatności.
 * Autor: Daniel
 */
@Service
public class ExternalPaymentService {
    
    private static final Logger logger = LogManager.getLogger(ExternalPaymentService.class);
    
    @Value("${payment.api.url}")
    private String paymentApiUrl;
    
    @Value("${payment.api.key}")
    private String paymentApiKey;
    
    /**
     * Przetwarza płatność przez zewnętrzne API
     * 
     * @param amount Kwota płatności
     * @param method Metoda płatności
     * @return true jeśli płatność powiodła się
     */
    public boolean processPayment(BigDecimal amount, String method) {
        logger.info("Wysyłanie żądania płatności do zewnętrznego API");
        logger.debug("URL: {}, Kwota: {}, Metoda: {}", paymentApiUrl, amount, method);
        
        try {
            // Przygotuj nagłówki
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", "Bearer " + paymentApiKey);
            headers.set("X-API-Version", "1.0");
            
            logger.info("Wysyłanie żądania POST do: {}", paymentApiUrl);
            
            // Symulacja odpowiedzi
            boolean success = simulatePaymentResponse(amount);
            
            if (success) {
                logger.info("Płatność przetworzona pomyślnie przez zewnętrzne API");
            } else {
                logger.warn("Płatność odrzucona przez zewnętrzne API");
            }
            
            return success;
            
        } catch (Exception e) {
            logger.error("Błąd podczas komunikacji z API płatności: {}", e.getMessage(), e);
            return false;
        }
    }
    
    /**
     * Sprawdza status płatności w zewnętrznym systemie
     * 
     * @param transactionId ID transakcji
     * @return Status płatności
     */
    public String checkPaymentStatus(String transactionId) {
        logger.info("Sprawdzanie statusu płatności: {}", transactionId);
        
        try {
            // Przygotuj nagłówki
            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", "Bearer " + paymentApiKey);
            
            // Symulacja
            String status = "COMPLETED";
            logger.info("Status płatności {}: {}", transactionId, status);
            
            return status;
            
        } catch (Exception e) {
            logger.error("Błąd podczas sprawdzania statusu płatności: {}", e.getMessage());
            return "UNKNOWN";
        }
    }
    
    /**
     * Symuluje odpowiedź zewnętrznego API płatności
     * W rzeczywistym środowisku ta metoda nie byłaby potrzebna
     */
    private boolean simulatePaymentResponse(BigDecimal amount) {
        logger.debug("Symulacja odpowiedzi API płatności (amount: {})", amount);
        
        // Symulacja: płatności poniżej 10000 PLN są akceptowane z małym ryzykiem odrzucenia
        double random = Math.random();
        boolean success = amount.compareTo(BigDecimal.valueOf(10000)) < 0 && random > 0.1;
        
        logger.debug("Symulowany wynik: {}", success ? "SUCCESS" : "FAILED");
        return success;
    }
}