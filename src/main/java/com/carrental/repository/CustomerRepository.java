package com.carrental.repository;

import com.carrental.model.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

/**
 * Repozytorium dla encji Customer.
 * Autor: Bartek
 */
@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {
    
    /**
     * Method query - znajdź po emailu
     */
    Optional<Customer> findByEmail(String email);
    
    /**
     * Method query - znajdź po numerze prawa jazdy
     */
    Optional<Customer> findByLicenseNumber(String licenseNumber);
    
    /**
     * JPQL Query - wyszukaj klientów po nazwisku
     */
    @Query("SELECT c FROM Customer c WHERE LOWER(c.lastName) LIKE LOWER(CONCAT('%', :lastName, '%'))")
    List<Customer> searchByLastName(@Param("lastName") String lastName);
    
    /**
     * Native Query - klienci z największą liczbą rezerwacji
     */
    @Query(value = "SELECT c.*, COUNT(r.id) as reservation_count " +
                   "FROM customers c " +
                   "LEFT JOIN reservations r ON c.id = r.customer_id " +
                   "GROUP BY c.id " +
                   "ORDER BY reservation_count DESC " +
                   "LIMIT :limit", nativeQuery = true)
    List<Customer> findTopCustomers(@Param("limit") int limit);
}
