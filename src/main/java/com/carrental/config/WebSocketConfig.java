package com.carrental.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

/**
 * Konfiguracja WebSocket dla powiadomień w czasie rzeczywistym.
 * Autor: Bartek
 */
@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {
    
    @Value("${app.websocket.endpoint:/ws}")
    private String websocketEndpoint;
    
    @Value("${app.websocket.topic:/topic}")
    private String topicPrefix;
    
    @Override
    public void configureMessageBroker(MessageBrokerRegistry config) {
        // Broker wiadomości
        config.enableSimpleBroker(topicPrefix);
        // Prefix dla wiadomości wysyłanych z klienta
        config.setApplicationDestinationPrefixes("/app");
    }
    
    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        // Endpoint WebSocket
        registry.addEndpoint(websocketEndpoint)
                .setAllowedOriginPatterns("*")
                .withSockJS();
    }
}
