package com.carrental.controller;

import com.carrental.service.PropertyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.HashMap;
import java.util.Map;

/**
 * Kontroler do testowania odczytu właściwości.
 * Autor: Daniel
 */
@RestController
@RequestMapping("/api/properties")
@Tag(name = "Properties", description = "Właściwości aplikacji")
public class PropertyController {
    
    @Autowired
    private PropertyService propertyService;
    
    /**
     * GET /api/properties - Pobierz właściwości aplikacji
     */
    @GetMapping
    @Operation(summary = "Pobierz właściwości aplikacji",
               description = "Zwraca właściwości wczytane z pliku properties")
    public ResponseEntity<Map<String, Object>> getProperties() {
        Map<String, Object> properties = new HashMap<>();
        properties.put("companyName", propertyService.getCompanyName());
        properties.put("companyEmail", propertyService.getCompanyEmail());
        properties.put("maxRentalDays", propertyService.getMaxRentalDays());
        properties.put("minCustomerAge", propertyService.getMinCustomerAge());
        properties.put("activeProfile", propertyService.getActiveProfile());
        
        return ResponseEntity.ok(properties);
    }
}
