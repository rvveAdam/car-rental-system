package com.carrental.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

/**
 * DTO dla encji Customer
 * Autor: Adam
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CustomerDTO {
    
    private Long id;
    
    @NotBlank(message = "Imię jest wymagane")
    @Size(max = 50, message = "Imię może mieć maksymalnie 50 znaków")
    private String firstName;
    
    @NotBlank(message = "Nazwisko jest wymagane")
    @Size(max = 50, message = "Nazwisko może mieć maksymalnie 50 znaków")
    private String lastName;
    
    @NotBlank(message = "Email jest wymagany")
    @Email(message = "Nieprawidłowy format emaila")
    @Size(max = 100, message = "Email może mieć maksymalnie 100 znaków")
    private String email;
    
    @NotBlank(message = "Telefon jest wymagany")
    @Pattern(regexp = "^[0-9+\\-\\s()]{9,20}$", message = "Nieprawidłowy format telefonu")
    private String phone;
    
    @NotBlank(message = "Numer prawa jazdy jest wymagany")
    @Size(max = 30, message = "Numer prawa jazdy może mieć maksymalnie 30 znaków")
    private String licenseNumber;
    
    private LocalDateTime createdAt;
}
