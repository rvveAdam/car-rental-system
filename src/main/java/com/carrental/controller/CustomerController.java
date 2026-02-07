package com.carrental.controller;

import com.carrental.dto.CustomerDTO;
import com.carrental.service.CustomerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * Kontroler REST dla operacji na klientach.
 * Realizuje pełny CRUD.
 * Autor: Adam
 */
@RestController
@RequestMapping("/api/customers")
@Tag(name = "Customers", description = "Zarządzanie klientami")
public class CustomerController {
    
    @Autowired
    private CustomerService customerService;
    
    /**
     * GET /api/customers - Pobierz wszystkich klientów
     */
    @GetMapping
    @Operation(summary = "Pobierz wszystkich klientów", 
               description = "Zwraca listę wszystkich klientów w systemie")
    public ResponseEntity<List<CustomerDTO>> getAllCustomers() {
        List<CustomerDTO> customers = customerService.findAll();
        return ResponseEntity.ok(customers);
    }
    
    /**
     * GET /api/customers/{id} - Pobierz klienta po ID
     */
    @GetMapping("/{id}")
    @Operation(summary = "Pobierz klienta", 
               description = "Zwraca szczegóły klienta o podanym ID")
    public ResponseEntity<CustomerDTO> getCustomerById(@PathVariable Long id) {
        CustomerDTO customer = customerService.findById(id);
        return ResponseEntity.ok(customer);
    }
    
    /**
     * GET /api/customers/email/{email} - Pobierz klienta po emailu
     */
    @GetMapping("/email/{email}")
    @Operation(summary = "Pobierz klienta po emailu", 
               description = "Zwraca klienta o podanym adresie email")
    public ResponseEntity<CustomerDTO> getCustomerByEmail(@PathVariable String email) {
        CustomerDTO customer = customerService.findByEmail(email);
        return ResponseEntity.ok(customer);
    }
    
    /**
     * POST /api/customers - Dodaj nowego klienta
     */
    @PostMapping
    @Operation(summary = "Dodaj klienta", 
               description = "Rejestruje nowego klienta w systemie")
    public ResponseEntity<CustomerDTO> createCustomer(@Valid @RequestBody CustomerDTO customerDTO) {
        CustomerDTO created = customerService.create(customerDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
    
    /**
     * PUT /api/customers/{id} - Aktualizuj klienta
     */
    @PutMapping("/{id}")
    @Operation(summary = "Aktualizuj klienta", 
               description = "Aktualizuje dane klienta o podanym ID")
    public ResponseEntity<CustomerDTO> updateCustomer(
            @PathVariable Long id, 
            @Valid @RequestBody CustomerDTO customerDTO) {
        CustomerDTO updated = customerService.update(id, customerDTO);
        return ResponseEntity.ok(updated);
    }
    
    /**
     * DELETE /api/customers/{id} - Usuń klienta
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "Usuń klienta", 
               description = "Usuwa klienta o podanym ID z systemu")
    public ResponseEntity<Void> deleteCustomer(@PathVariable Long id) {
        customerService.delete(id);
        return ResponseEntity.noContent().build();
    }
}