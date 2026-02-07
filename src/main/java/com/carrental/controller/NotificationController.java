package com.carrental.controller;

import com.carrental.service.NotificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

/**
 * Kontroler WebSocket dla powiadomień.
 * Autor: Bartek
 */
@RestController
@RequestMapping("/api/notifications")
@Tag(name = "Notifications", description = "Powiadomienia WebSocket")
public class NotificationController {
    
    @Autowired
    private NotificationService notificationService;
    
    /**
     * POST /api/notifications/send - Wyślij powiadomienie testowe
     */
    @PostMapping("/send")
    @Operation(summary = "Wyślij powiadomienie testowe")
    public ResponseEntity<String> sendTestNotification(@RequestBody Map<String, String> payload) {
        String message = payload.getOrDefault("message", "Test notification");
        notificationService.sendGeneralNotification(message);
        return ResponseEntity.ok("Powiadomienie wysłane");
    }
    
    /**
     * WebSocket endpoint - odbiera i rozsyła wiadomości
     */
    @MessageMapping("/notify")
    @SendTo("/topic/notifications")
    public Map<String, Object> handleNotification(Map<String, String> message) {
        return Map.of(
            "type", "USER_MESSAGE",
            "message", message.getOrDefault("message", ""),
            "timestamp", System.currentTimeMillis()
        );
    }
}