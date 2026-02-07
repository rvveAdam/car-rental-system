package com.carrental.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO dla encji Payment
 * Autor: Adam
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PaymentDTO {
    
    private Long id;
    
    @NotNull(message = "ID rezerwacji jest wymagane")
    private Long reservationId;
    
    @NotNull(message = "Kwota jest wymagana")
    @DecimalMin(value = "0.01", message = "Kwota musi być większa niż 0")
    private BigDecimal amount;
    
    private LocalDateTime paymentDate;
    
    @NotBlank(message = "Metoda płatności jest wymagana")
    private String paymentMethod;
    
    @NotBlank(message = "Status płatności jest wymagany")
    private String status;
    
    private String transactionId;
}