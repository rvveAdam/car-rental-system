package com.carrental.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.carrental.dto.CarDTO;
import com.carrental.service.CarService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

/**
 * Kontroler REST dla operacji na samochodach.
 * Realizuje pełny CRUD.
 * Autor: Adam
 */
@RestController
@RequestMapping("/api/cars")
@Tag(name = "Cars", description = "Zarządzanie samochodami")
public class CarController {
    
    @Autowired
    private CarService carService;
    
    /**
     * GET /api/cars - Pobierz wszystkie samochody
     */
    @GetMapping
    @Operation(summary = "Pobierz wszystkie samochody", 
               description = "Zwraca listę wszystkich samochodów w systemie")
    public ResponseEntity<List<CarDTO>> getAllCars() {
        List<CarDTO> cars = carService.findAll();
        return ResponseEntity.ok(cars);
    }
    
    /**
     * GET /api/cars/{id} - Pobierz samochód po ID
     */
    @GetMapping("/{id}")
    @Operation(summary = "Pobierz samochód", 
               description = "Zwraca szczegóły samochodu o podanym ID")
    public ResponseEntity<CarDTO> getCarById(@PathVariable Long id) {
        CarDTO car = carService.findById(id);
        return ResponseEntity.ok(car);
    }
    
    /**
     * GET /api/cars/available - Pobierz dostępne samochody
     */
    @GetMapping("/available")
    @Operation(summary = "Pobierz dostępne samochody", 
               description = "Zwraca listę samochodów dostępnych do wypożyczenia")
    public ResponseEntity<List<CarDTO>> getAvailableCars() {
        List<CarDTO> cars = carService.findAvailableCars();
        return ResponseEntity.ok(cars);
    }
    
    /**
     * POST /api/cars - Dodaj nowy samochód
     */
    @PostMapping
    @Operation(summary = "Dodaj samochód", 
               description = "Tworzy nowy samochód w systemie")
    public ResponseEntity<CarDTO> createCar(@Valid @RequestBody CarDTO carDTO) {
        CarDTO created = carService.create(carDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
    
    /**
     * PUT /api/cars/{id} - Aktualizuj samochód
     */
    @PutMapping("/{id}")
    @Operation(summary = "Aktualizuj samochód", 
               description = "Aktualizuje dane samochodu o podanym ID")
    public ResponseEntity<CarDTO> updateCar(
            @PathVariable Long id, 
            @Valid @RequestBody CarDTO carDTO) {
        CarDTO updated = carService.update(id, carDTO);
        return ResponseEntity.ok(updated);
    }
    
    /**
     * DELETE /api/cars/{id} - Usuń samochód
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "Usuń samochód", 
               description = "Usuwa samochód o podanym ID z systemu")
    public ResponseEntity<Void> deleteCar(@PathVariable Long id) {
        carService.delete(id);
        return ResponseEntity.noContent().build();
    }
}