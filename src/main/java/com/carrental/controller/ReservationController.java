package com.carrental.controller;

import com.carrental.dto.ReservationDTO;
import com.carrental.service.ReservationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * Kontroler REST dla operacji na rezerwacjach.
 * Realizuje pełny CRUD.
 * Autor: Adam
 */
@RestController
@RequestMapping("/api/reservations")
@Tag(name = "Reservations", description = "Zarządzanie rezerwacjami")
public class ReservationController {
    
    @Autowired
    private ReservationService reservationService;
    
    /**
     * GET /api/reservations - Pobierz wszystkie rezerwacje
     */
    @GetMapping
    @Operation(summary = "Pobierz wszystkie rezerwacje", 
               description = "Zwraca listę wszystkich rezerwacji w systemie")
    public ResponseEntity<List<ReservationDTO>> getAllReservations() {
        List<ReservationDTO> reservations = reservationService.findAll();
        return ResponseEntity.ok(reservations);
    }
    
    /**
     * GET /api/reservations/{id} - Pobierz rezerwację po ID
     */
    @GetMapping("/{id}")
    @Operation(summary = "Pobierz rezerwację", 
               description = "Zwraca szczegóły rezerwacji o podanym ID")
    public ResponseEntity<ReservationDTO> getReservationById(@PathVariable Long id) {
        ReservationDTO reservation = reservationService.findById(id);
        return ResponseEntity.ok(reservation);
    }
    
    /**
     * GET /api/reservations/customer/{customerId} - Pobierz rezerwacje klienta
     */
    @GetMapping("/customer/{customerId}")
    @Operation(summary = "Pobierz rezerwacje klienta", 
               description = "Zwraca wszystkie rezerwacje danego klienta")
    public ResponseEntity<List<ReservationDTO>> getReservationsByCustomer(
            @PathVariable Long customerId) {
        List<ReservationDTO> reservations = reservationService.findByCustomerId(customerId);
        return ResponseEntity.ok(reservations);
    }
    
    /**
     * POST /api/reservations - Utwórz nową rezerwację
     */
    @PostMapping
    @Operation(summary = "Utwórz rezerwację", 
               description = "Tworzy nową rezerwację w systemie")
    public ResponseEntity<ReservationDTO> createReservation(
            @Valid @RequestBody ReservationDTO reservationDTO) {
        ReservationDTO created = reservationService.create(reservationDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
    
    /**
     * PUT /api/reservations/{id}/status - Zmień status rezerwacji
     */
    @PutMapping("/{id}/status")
    @Operation(summary = "Zmień status rezerwacji", 
               description = "Aktualizuje status rezerwacji")
    public ResponseEntity<ReservationDTO> updateReservationStatus(
            @PathVariable Long id, 
            @RequestParam String status) {
        ReservationDTO updated = reservationService.updateStatus(id, status);
        return ResponseEntity.ok(updated);
    }
    
    /**
     * DELETE /api/reservations/{id} - Anuluj rezerwację
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "Anuluj rezerwację", 
               description = "Anuluje rezerwację o podanym ID")
    public ResponseEntity<Void> cancelReservation(@PathVariable Long id) {
        reservationService.cancel(id);
        return ResponseEntity.noContent().build();
    }
}