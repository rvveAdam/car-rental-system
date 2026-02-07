package com.carrental.service;

import com.carrental.dto.PaymentDTO;
import com.carrental.exception.ResourceNotFoundException;
import com.carrental.model.Payment;
import com.carrental.model.Reservation;
import com.carrental.repository.PaymentRepository;
import com.carrental.repository.ReservationRepository;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Serwis obsługujący logikę biznesową dla płatności.
 * Autor: Daniel
 */
@Service
@Transactional
public class PaymentService {
    
    private static final Logger logger = LogManager.getLogger(PaymentService.class);
    
    @Autowired
    private PaymentRepository paymentRepository;
    
    @Autowired
    private ReservationRepository reservationRepository;
    
    @Autowired
    private ExternalPaymentService externalPaymentService;
    
    @Autowired
    private NotificationService notificationService;
    
    public List<PaymentDTO> findAll() {
        logger.info("Pobieranie wszystkich płatności");
        return paymentRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public PaymentDTO findById(Long id) {
        logger.info("Pobieranie płatności o ID: {}", id);
        Payment payment = paymentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Płatność nie znaleziona: " + id));
        return convertToDTO(payment);
    }
    
    public PaymentDTO findByReservationId(Long reservationId) {
        logger.info("Pobieranie płatności dla rezerwacji: {}", reservationId);
        Payment payment = paymentRepository.findByReservationId(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException(
                    "Płatność dla rezerwacji nie znaleziona: " + reservationId));
        return convertToDTO(payment);
    }
    
    public PaymentDTO create(PaymentDTO paymentDTO) {
        logger.info("Tworzenie nowej płatności dla rezerwacji: {}", 
                   paymentDTO.getReservationId());
        
        Reservation reservation = reservationRepository.findById(paymentDTO.getReservationId())
                .orElseThrow(() -> new ResourceNotFoundException("Rezerwacja nie znaleziona"));
        
        Payment payment = new Payment();
        payment.setReservation(reservation);
        payment.setAmount(paymentDTO.getAmount());
        payment.setPaymentMethod(Payment.PaymentMethod.valueOf(paymentDTO.getPaymentMethod()));
        payment.setStatus(Payment.PaymentStatus.PENDING);
        
        Payment saved = paymentRepository.save(payment);
        logger.info("Płatność utworzona z ID: {}", saved.getId());
        
        return convertToDTO(saved);
    }
    
    public PaymentDTO processPayment(Long id) {
        logger.info("Przetwarzanie płatności: {}", id);
        
        Payment payment = paymentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Płatność nie znaleziona: " + id));
        
        // Wywołaj zewnętrzne API płatności
        boolean success = externalPaymentService.processPayment(
            payment.getAmount(), 
            payment.getPaymentMethod().name()
        );
        
        if (success) {
            payment.setStatus(Payment.PaymentStatus.COMPLETED);
            payment.setTransactionId("TXN-" + System.currentTimeMillis());
            logger.info("Płatność zakończona pomyślnie: {}", id);
            
            notificationService.sendPaymentNotification(
                "Płatność " + id + " zakończona pomyślnie"
            );
        } else {
            payment.setStatus(Payment.PaymentStatus.FAILED);
            logger.error("Płatność nieudana: {}", id);
            
            notificationService.sendPaymentNotification(
                "Płatność " + id + " nieudana"
            );
        }
        
        Payment updated = paymentRepository.save(payment);
        return convertToDTO(updated);
    }
    
    private PaymentDTO convertToDTO(Payment payment) {
        PaymentDTO dto = new PaymentDTO();
        dto.setId(payment.getId());
        dto.setReservationId(payment.getReservation().getId());
        dto.setAmount(payment.getAmount());
        dto.setPaymentDate(payment.getPaymentDate());
        dto.setPaymentMethod(payment.getPaymentMethod().name());
        dto.setStatus(payment.getStatus().name());
        dto.setTransactionId(payment.getTransactionId());
        return dto;
    }
}