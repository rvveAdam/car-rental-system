package com.carrental.controller;

import com.carrental.dto.PaymentDTO;
import com.carrental.service.PaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * Kontroler REST dla operacji na płatnościach.
 * Realizuje pełny CRUD.
 * Autor: Adam
 */
@RestController
@RequestMapping("/api/payments")
@Tag(name = "Payments", description = "Zarządzanie płatnościami")
public class PaymentController {
    
    @Autowired
    private PaymentService paymentService;
    
    /**
     * GET /api/payments - Pobierz wszystkie płatności
     */
    @GetMapping
    @Operation(summary = "Pobierz wszystkie płatności", 
               description = "Zwraca listę wszystkich płatności w systemie")
    public ResponseEntity<List<PaymentDTO>> getAllPayments() {
        List<PaymentDTO> payments = paymentService.findAll();
        return ResponseEntity.ok(payments);
    }
    
    /**
     * GET /api/payments/{id} - Pobierz płatność po ID
     */
    @GetMapping("/{id}")
    @Operation(summary = "Pobierz płatność", 
               description = "Zwraca szczegóły płatności o podanym ID")
    public ResponseEntity<PaymentDTO> getPaymentById(@PathVariable Long id) {
        PaymentDTO payment = paymentService.findById(id);
        return ResponseEntity.ok(payment);
    }
    
    /**
     * GET /api/payments/reservation/{reservationId} - Płatność dla rezerwacji
     */
    @GetMapping("/reservation/{reservationId}")
    @Operation(summary = "Pobierz płatność dla rezerwacji", 
               description = "Zwraca płatność związaną z daną rezerwacją")
    public ResponseEntity<PaymentDTO> getPaymentByReservation(
            @PathVariable Long reservationId) {
        PaymentDTO payment = paymentService.findByReservationId(reservationId);
        return ResponseEntity.ok(payment);
    }
    
    /**
     * POST /api/payments - Zarejestruj płatność
     */
    @PostMapping
    @Operation(summary = "Zarejestruj płatność", 
               description = "Tworzy nową płatność w systemie")
    public ResponseEntity<PaymentDTO> createPayment(@Valid @RequestBody PaymentDTO paymentDTO) {
        PaymentDTO created = paymentService.create(paymentDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
    
    /**
     * POST /api/payments/{id}/process - Przetwórz płatność przez zewnętrzne API
     */
    @PostMapping("/{id}/process")
    @Operation(summary = "Przetwórz płatność", 
               description = "Wysyła płatność do zewnętrznego systemu płatności")
    public ResponseEntity<PaymentDTO> processPayment(@PathVariable Long id) {
        PaymentDTO processed = paymentService.processPayment(id);
        return ResponseEntity.ok(processed);
    }
}