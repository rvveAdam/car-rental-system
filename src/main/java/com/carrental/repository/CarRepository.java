package com.carrental.repository;

import com.carrental.model.Car;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Repozytorium dla encji Car.
 * Zawiera Query i NativeQuery zgodnie z wymaganiami.
 * Autor: Bartek
 */
@Repository
public interface CarRepository extends JpaRepository<Car, Long> {
    
    // Podstawowe metody z JPA (findAll, findById, save, delete)
    
    /**
     * JPQL Query - znajdź samochody po statusie
     */
    @Query("SELECT c FROM Car c WHERE c.status = :status")
    List<Car> findByStatus(@Param("status") Car.CarStatus status);
    
    /**
     * JPQL Query - znajdź dostępne samochody w przedziale cenowym
     */
    @Query("SELECT c FROM Car c WHERE c.status = 'AVAILABLE' " +
           "AND c.dailyPrice BETWEEN :minPrice AND :maxPrice")
    List<Car> findAvailableCarsInPriceRange(
        @Param("minPrice") BigDecimal minPrice,
        @Param("maxPrice") BigDecimal maxPrice
    );
    
    /**
     * Native Query - znajdź samochody po marce
     */
    @Query(value = "SELECT * FROM cars WHERE brand = :brand", nativeQuery = true)
    List<Car> findByBrandNative(@Param("brand") String brand);
    
    /**
     * Native Query - statystyki samochodów po statusie
     */
    @Query(value = "SELECT status, COUNT(*) as count FROM cars " +
                   "GROUP BY status", nativeQuery = true)
    List<Object[]> getCarStatusStatistics();
    
    /**
     * Method query - znajdź po numerze rejestracyjnym
     */
    Optional<Car> findByRegistrationNumber(String registrationNumber);
    
    /**
     * Method query - znajdź po marce i modelu
     */
    List<Car> findByBrandAndModel(String brand, String model);


}