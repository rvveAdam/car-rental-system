package com.carrental.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Encja reprezentująca płatność za wypożyczenie.
 * Autor: Bartek
 */
@Entity
@Table(name = "payments")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Payment {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reservation_id", nullable = false)
    private Reservation reservation;
    
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal amount;
    
    @Column(nullable = false)
    private LocalDateTime paymentDate;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PaymentMethod paymentMethod;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PaymentStatus status = PaymentStatus.PENDING;
    
    @Column(length = 100)
    private String transactionId; // ID z zewnętrznego systemu płatności
    
    @PrePersist
    protected void onCreate() {
        if (paymentDate == null) {
            paymentDate = LocalDateTime.now();
        }
    }
    
    /**
     * Metoda płatności
     */
    public enum PaymentMethod {
        CARD,      // Karta płatnicza
        CASH,      // Gotówka
        TRANSFER   // Przelew bankowy
    }
    
    /**
     * Status płatności
     */
    public enum PaymentStatus {
        PENDING,    // Oczekująca
        COMPLETED,  // Zakończona
        FAILED      // Nieudana
    }
}