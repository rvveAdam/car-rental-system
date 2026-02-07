package com.carrental.repository;

import com.carrental.model.Reservation;
import java.math.BigDecimal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;

/**
 * Repozytorium dla encji Reservation.
 * Autor: Bartek
 */
@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    
    /**
     * Method query - znajdź rezerwacje po statusie
     */
    List<Reservation> findByStatus(Reservation.ReservationStatus status);
    
    /**
     * Method query - znajdź rezerwacje dla klienta
     */
    List<Reservation> findByCustomerId(Long customerId);
    
    /**
     * Method query - znajdź rezerwacje dla samochodu
     */
    List<Reservation> findByCarId(Long carId);
    
    /**
     * JPQL Query - sprawdź czy samochód jest dostępny w danym okresie
     */
    @Query("SELECT COUNT(r) FROM Reservation r WHERE r.car.id = :carId " +
           "AND r.status IN ('CONFIRMED', 'ACTIVE') " +
           "AND ((r.startDate <= :endDate AND r.endDate >= :startDate))")
    Long countConflictingReservations(
        @Param("carId") Long carId,
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate
    );
    
    /**
     * Native Query - rezerwacje kończące się w najbliższych dniach
     */
    @Query(value = "SELECT * FROM reservations " +
                   "WHERE status = 'ACTIVE' " +
                   "AND end_date BETWEEN CURRENT_DATE AND DATE_ADD(CURRENT_DATE, INTERVAL :days DAY) " +
                   "ORDER BY end_date ASC", nativeQuery = true)
    List<Reservation> findReservationsEndingSoon(@Param("days") int days);
    
    /**
     * JPQL Query - suma przychodów z rezerwacji
     */
    @Query("SELECT SUM(r.totalCost) FROM Reservation r " +
           "WHERE r.status = 'COMPLETED' " +
           "AND r.startDate >= :fromDate AND r.endDate <= :toDate")
    BigDecimal calculateRevenueInPeriod(
        @Param("fromDate") LocalDate fromDate,
        @Param("toDate") LocalDate toDate
    );
}