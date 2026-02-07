package com.carrental.service;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Serwis do wysyłania powiadomień przez WebSocket.
 * Autor: Bartek
 */
@Service
public class NotificationService {
    
    private static final Logger logger = LogManager.getLogger(NotificationService.class);
    
    @Autowired
    private SimpMessagingTemplate messagingTemplate;
    
    /**
     * Wysyła powiadomienie o rezerwacji
     */
    public void sendReservationNotification(String message) {
        logger.info("Wysyłanie powiadomienia o rezerwacji: {}", message);
        
        Map<String, Object> notification = new HashMap<>();
        notification.put("type", "RESERVATION");
        notification.put("message", message);
        notification.put("timestamp", LocalDateTime.now().toString());
        
        messagingTemplate.convertAndSend("/topic/reservations", notification);
    }
    
    /**
     * Wysyła powiadomienie o płatności
     */
    public void sendPaymentNotification(String message) {
        logger.info("Wysyłanie powiadomienia o płatności: {}", message);
        
        Map<String, Object> notification = new HashMap<>();
        notification.put("type", "PAYMENT");
        notification.put("message", message);
        notification.put("timestamp", LocalDateTime.now().toString());
        
        messagingTemplate.convertAndSend("/topic/payments", notification);
    }
    
    /**
     * Wysyła ogólne powiadomienie
     */
    public void sendGeneralNotification(String message) {
        logger.info("Wysyłanie ogólnego powiadomienia: {}", message);
        
        Map<String, Object> notification = new HashMap<>();
        notification.put("type", "GENERAL");
        notification.put("message", message);
        notification.put("timestamp", LocalDateTime.now().toString());
        
        messagingTemplate.convertAndSend("/topic/notifications", notification);
    }
}
