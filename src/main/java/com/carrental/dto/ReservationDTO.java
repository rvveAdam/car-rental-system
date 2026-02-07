package com.carrental.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * DTO dla encji Reservation
 * Autor: Adam
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReservationDTO {
    
    private Long id;
    
    @NotNull(message = "ID klienta jest wymagane")
    private Long customerId;
    
    @NotNull(message = "ID samochodu jest wymagane")
    private Long carId;
    
    @NotNull(message = "Data rozpoczęcia jest wymagana")
    @FutureOrPresent(message = "Data rozpoczęcia nie może być w przeszłości")
    private LocalDate startDate;
    
    @NotNull(message = "Data zakończenia jest wymagana")
    @Future(message = "Data zakończenia musi być w przyszłości")
    private LocalDate endDate;
    
    @NotBlank(message = "Status jest wymagany")
    private String status;
    
    @NotNull(message = "Całkowity koszt jest wymagany")
    @DecimalMin(value = "0.01", message = "Koszt musi być większy niż 0")
    private BigDecimal totalCost;
    
    private LocalDateTime createdAt;
    
    // Dodatkowe informacje (opcjonalne, do wyświetlania)
    private String customerName;
    private String carInfo;
}