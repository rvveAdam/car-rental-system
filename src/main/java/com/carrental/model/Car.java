package com.carrental.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;

/**
 * Encja reprezentująca samochód w systemie wypożyczalni.
 * Autor: Bartek
 */
@Entity
@Table(name = "cars")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Car {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, length = 50)
    private String brand;
    
    @Column(nullable = false, length = 50)
    private String model;
    
    @Column(nullable = false)
    private Integer productionYear;
    
    @Column(nullable = false, unique = true, length = 20)
    private String registrationNumber;
    
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal dailyPrice;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CarStatus status = CarStatus.AVAILABLE;
    
    @Column(length = 30)
    private String category; // SEDAN, SUV, SPORT, VAN
    
    /**
     * Status samochodu w systemie
     */
    public enum CarStatus {
        AVAILABLE,      // Dostępny do wypożyczenia
        RENTED,        // Obecnie wypożyczony
        MAINTENANCE    // W serwisie
    }
}
