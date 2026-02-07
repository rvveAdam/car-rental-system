package com.carrental.service;

import com.carrental.dto.CarDTO;
import com.carrental.exception.ResourceNotFoundException;
import com.carrental.model.Car;
import com.carrental.repository.CarRepository;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Serwis obsługujący logikę biznesową dla samochodów.
 * Autor: Adam, Bartek
 */
@Service
@Transactional
public class CarService {

    private static final Logger logger = LogManager.getLogger(CarService.class);

    @Autowired
    private CarRepository carRepository;

    public List<CarDTO> findAll() {
        logger.info("Pobieranie wszystkich samochodów");
        return carRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public CarDTO findById(Long id) {
        logger.info("Pobieranie samochodu o ID: {}", id);
        Car car = carRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Samochód nie znaleziony: " + id));
        return convertToDTO(car);
    }

    public List<CarDTO> findAvailableCars() {
        logger.info("Pobieranie dostępnych samochodów");
        return carRepository.findByStatus(Car.CarStatus.AVAILABLE).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public CarDTO create(CarDTO carDTO) {
        logger.info("Tworzenie nowego samochodu: {} {}", carDTO.getBrand(), carDTO.getModel());
        Car car = convertToEntity(carDTO);
        Car saved = carRepository.save(car);
        logger.info("Samochód utworzony z ID: {}", saved.getId());
        return convertToDTO(saved);
    }

    public CarDTO update(Long id, CarDTO carDTO) {
        logger.info("Aktualizacja samochodu o ID: {}", id);
        Car car = carRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Samochód nie znaleziony: " + id));

        car.setBrand(carDTO.getBrand());
        car.setModel(carDTO.getModel());
        car.setProductionYear(carDTO.getYear());            // <-- ZMIANA
        car.setRegistrationNumber(carDTO.getRegistrationNumber());
        car.setDailyPrice(carDTO.getDailyPrice());
        car.setStatus(Car.CarStatus.valueOf(carDTO.getStatus()));
        car.setCategory(carDTO.getCategory());

        Car updated = carRepository.save(car);
        logger.info("Samochód zaktualizowany: {}", id);
        return convertToDTO(updated);
    }

    public void delete(Long id) {
        logger.info("Usuwanie samochodu o ID: {}", id);
        if (!carRepository.existsById(id)) {
            throw new ResourceNotFoundException("Samochód nie znaleziony: " + id);
        }
        carRepository.deleteById(id);
        logger.info("Samochód usunięty: {}", id);
    }

    private CarDTO convertToDTO(Car car) {
        CarDTO dto = new CarDTO();
        dto.setId(car.getId());
        dto.setBrand(car.getBrand());
        dto.setModel(car.getModel());
        dto.setYear(car.getProductionYear());               // <-- ZMIANA
        dto.setRegistrationNumber(car.getRegistrationNumber());
        dto.setDailyPrice(car.getDailyPrice());
        dto.setStatus(car.getStatus().name());
        dto.setCategory(car.getCategory());
        return dto;
    }

    private Car convertToEntity(CarDTO dto) {
        Car car = new Car();
        car.setBrand(dto.getBrand());
        car.setModel(dto.getModel());
        car.setProductionYear(dto.getYear());               // <-- ZMIANA
        car.setRegistrationNumber(dto.getRegistrationNumber());
        car.setDailyPrice(dto.getDailyPrice());
        car.setStatus(Car.CarStatus.valueOf(dto.getStatus()));
        car.setCategory(dto.getCategory());
        return car;
    }
}