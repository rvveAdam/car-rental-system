package com.carrental.service;

import com.carrental.dto.ReservationDTO;
import com.carrental.exception.ResourceNotFoundException;
import com.carrental.model.Car;
import com.carrental.model.Customer;
import com.carrental.model.Reservation;
import com.carrental.repository.CarRepository;
import com.carrental.repository.CustomerRepository;
import com.carrental.repository.ReservationRepository;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Serwis obsługujący logikę biznesową dla rezerwacji.
 * Autor: Bartek
 */
@Service
@Transactional
public class ReservationService {
    
    private static final Logger logger = LogManager.getLogger(ReservationService.class);
    
    @Autowired
    private ReservationRepository reservationRepository;
    
    @Autowired
    private CarRepository carRepository;
    
    @Autowired
    private CustomerRepository customerRepository;
    
    @Autowired
    private NotificationService notificationService;
    
    public List<ReservationDTO> findAll() {
        logger.info("Pobieranie wszystkich rezerwacji");
        return reservationRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public ReservationDTO findById(Long id) {
        logger.info("Pobieranie rezerwacji o ID: {}", id);
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Rezerwacja nie znaleziona: " + id));
        return convertToDTO(reservation);
    }
    
    public List<ReservationDTO> findByCustomerId(Long customerId) {
        logger.info("Pobieranie rezerwacji dla klienta: {}", customerId);
        return reservationRepository.findByCustomerId(customerId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public ReservationDTO create(ReservationDTO reservationDTO) {
        logger.info("Tworzenie nowej rezerwacji");
        
        // Pobierz klienta i samochód
        Customer customer = customerRepository.findById(reservationDTO.getCustomerId())
                .orElseThrow(() -> new ResourceNotFoundException("Klient nie znaleziony"));
        
        Car car = carRepository.findById(reservationDTO.getCarId())
                .orElseThrow(() -> new ResourceNotFoundException("Samochód nie znaleziony"));
        
        // Sprawdź dostępność samochodu
        Long conflicts = reservationRepository.countConflictingReservations(
            car.getId(), 
            reservationDTO.getStartDate(), 
            reservationDTO.getEndDate()
        );
        
        if (conflicts > 0) {
            throw new IllegalArgumentException("Samochód jest niedostępny w wybranym terminie");
        }
        
        // Oblicz koszt
        long days = ChronoUnit.DAYS.between(
            reservationDTO.getStartDate(), 
            reservationDTO.getEndDate()
        ) + 1;
        BigDecimal totalCost = car.getDailyPrice().multiply(BigDecimal.valueOf(days));
        
        // Utwórz rezerwację
        Reservation reservation = new Reservation();
        reservation.setCustomer(customer);
        reservation.setCar(car);
        reservation.setStartDate(reservationDTO.getStartDate());
        reservation.setEndDate(reservationDTO.getEndDate());
        reservation.setStatus(Reservation.ReservationStatus.PENDING);
        reservation.setTotalCost(totalCost);
        
        Reservation saved = reservationRepository.save(reservation);
        
        // Zmień status samochodu
        car.setStatus(Car.CarStatus.RENTED);
        carRepository.save(car);
        
        logger.info("Rezerwacja utworzona z ID: {}", saved.getId());
        
        // Wyślij powiadomienie WebSocket
        notificationService.sendReservationNotification(
            "Nowa rezerwacja utworzona: " + saved.getId()
        );
        
        return convertToDTO(saved);
    }
    
    public ReservationDTO updateStatus(Long id, String status) {
        logger.info("Zmiana statusu rezerwacji {} na {}", id, status);
        
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Rezerwacja nie znaleziona: " + id));
        
        Reservation.ReservationStatus newStatus = Reservation.ReservationStatus.valueOf(status);
        reservation.setStatus(newStatus);
        
        // Jeśli rezerwacja zakończona, zmień status samochodu
        if (newStatus == Reservation.ReservationStatus.COMPLETED) {
            Car car = reservation.getCar();
            car.setStatus(Car.CarStatus.AVAILABLE);
            carRepository.save(car);
        }
        
        Reservation updated = reservationRepository.save(reservation);
        
        notificationService.sendReservationNotification(
            "Status rezerwacji " + id + " zmieniony na: " + status
        );
        
        return convertToDTO(updated);
    }
    
    public void cancel(Long id) {
        logger.info("Anulowanie rezerwacji: {}", id);
        
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Rezerwacja nie znaleziona: " + id));
        
        reservation.setStatus(Reservation.ReservationStatus.CANCELLED);
        
        // Zwolnij samochód
        Car car = reservation.getCar();
        car.setStatus(Car.CarStatus.AVAILABLE);
        carRepository.save(car);
        
        reservationRepository.save(reservation);
        
        notificationService.sendReservationNotification(
            "Rezerwacja " + id + " została anulowana"
        );
        
        logger.info("Rezerwacja anulowana: {}", id);
    }
    
    private ReservationDTO convertToDTO(Reservation reservation) {
        ReservationDTO dto = new ReservationDTO();
        dto.setId(reservation.getId());
        dto.setCustomerId(reservation.getCustomer().getId());
        dto.setCarId(reservation.getCar().getId());
        dto.setStartDate(reservation.getStartDate());
        dto.setEndDate(reservation.getEndDate());
        dto.setStatus(reservation.getStatus().name());
        dto.setTotalCost(reservation.getTotalCost());
        dto.setCreatedAt(reservation.getCreatedAt());
        dto.setCustomerName(reservation.getCustomer().getFullName());
        dto.setCarInfo(reservation.getCar().getBrand() + " " + reservation.getCar().getModel());
        return dto;
    }
}