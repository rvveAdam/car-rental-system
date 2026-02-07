package com.carrental.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;

/**
 * DTO dla encji Car
 * Autor: Adam
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CarDTO {
    
    private Long id;
    
    @NotBlank(message = "Marka jest wymagana")
    @Size(max = 50, message = "Marka może mieć maksymalnie 50 znaków")
    private String brand;
    
    @NotBlank(message = "Model jest wymagany")
    @Size(max = 50, message = "Model może mieć maksymalnie 50 znaków")
    private String model;
    
    @NotNull(message = "Rok produkcji jest wymagany")
    @Min(value = 1900, message = "Rok produkcji musi być większy niż 1900")
    @Max(value = 2030, message = "Rok produkcji nie może być większy niż 2030")
    private Integer year;
    
    @NotBlank(message = "Numer rejestracyjny jest wymagany")
    @Size(max = 20, message = "Numer rejestracyjny może mieć maksymalnie 20 znaków")
    private String registrationNumber;
    
    @NotNull(message = "Cena dzienna jest wymagana")
    @DecimalMin(value = "0.01", message = "Cena musi być większa niż 0")
    private BigDecimal dailyPrice;
    
    @NotBlank(message = "Status jest wymagany")
    private String status;
    
    @Size(max = 30, message = "Kategoria może mieć maksymalnie 30 znaków")
    private String category;
}
