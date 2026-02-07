package com.carrental.repository;

import com.carrental.model.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repozytorium dla encji Payment.
 * Autor: Bartek
 */
@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {
    
    /**
     * Method query - znajdź płatność po ID rezerwacji
     */
    Optional<Payment> findByReservationId(Long reservationId);
    
    /**
     * Method query - znajdź płatności po statusie
     */
    List<Payment> findByStatus(Payment.PaymentStatus status);
    
    /**
     * JPQL Query - znajdź płatności w okresie czasu
     */
    @Query("SELECT p FROM Payment p WHERE p.paymentDate BETWEEN :startDate AND :endDate")
    List<Payment> findPaymentsInDateRange(
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate
    );
    
    /**
     * Native Query - suma płatności według metody
     */
    @Query(value = "SELECT payment_method, SUM(amount) as total " +
                   "FROM payments " +
                   "WHERE status = 'COMPLETED' " +
                   "GROUP BY payment_method", nativeQuery = true)
    List<Object[]> getPaymentStatisticsByMethod();
    
    /**
     * Method query - znajdź po ID transakcji zewnętrznej
     */
    Optional<Payment> findByTransactionId(String transactionId);
}