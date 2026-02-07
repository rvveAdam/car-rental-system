package com.carrental.service;

import com.carrental.dto.CustomerDTO;
import com.carrental.exception.ResourceNotFoundException;
import com.carrental.model.Customer;
import com.carrental.repository.CustomerRepository;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Serwis obsługujący logikę biznesową dla klientów.
 * Autor: Adam, Bartek
 */
@Service
@Transactional
public class CustomerService {
    
    private static final Logger logger = LogManager.getLogger(CustomerService.class);
    
    @Autowired
    private CustomerRepository customerRepository;
    
    public List<CustomerDTO> findAll() {
        logger.info("Pobieranie wszystkich klientów");
        return customerRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public CustomerDTO findById(Long id) {
        logger.info("Pobieranie klienta o ID: {}", id);
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Klient nie znaleziony: " + id));
        return convertToDTO(customer);
    }
    
    public CustomerDTO findByEmail(String email) {
        logger.info("Pobieranie klienta po emailu: {}", email);
        Customer customer = customerRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Klient nie znaleziony: " + email));
        return convertToDTO(customer);
    }
    
    public CustomerDTO create(CustomerDTO customerDTO) {
        logger.info("Tworzenie nowego klienta: {} {}", 
                   customerDTO.getFirstName(), customerDTO.getLastName());
        Customer customer = convertToEntity(customerDTO);
        Customer saved = customerRepository.save(customer);
        logger.info("Klient utworzony z ID: {}", saved.getId());
        return convertToDTO(saved);
    }
    
    public CustomerDTO update(Long id, CustomerDTO customerDTO) {
        logger.info("Aktualizacja klienta o ID: {}", id);
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Klient nie znaleziony: " + id));
        
        customer.setFirstName(customerDTO.getFirstName());
        customer.setLastName(customerDTO.getLastName());
        customer.setEmail(customerDTO.getEmail());
        customer.setPhone(customerDTO.getPhone());
        customer.setLicenseNumber(customerDTO.getLicenseNumber());
        
        Customer updated = customerRepository.save(customer);
        logger.info("Klient zaktualizowany: {}", id);
        return convertToDTO(updated);
    }
    
    public void delete(Long id) {
        logger.info("Usuwanie klienta o ID: {}", id);
        if (!customerRepository.existsById(id)) {
            throw new ResourceNotFoundException("Klient nie znaleziony: " + id);
        }
        customerRepository.deleteById(id);
        logger.info("Klient usunięty: {}", id);
    }
    
    private CustomerDTO convertToDTO(Customer customer) {
        CustomerDTO dto = new CustomerDTO();
        dto.setId(customer.getId());
        dto.setFirstName(customer.getFirstName());
        dto.setLastName(customer.getLastName());
        dto.setEmail(customer.getEmail());
        dto.setPhone(customer.getPhone());
        dto.setLicenseNumber(customer.getLicenseNumber());
        dto.setCreatedAt(customer.getCreatedAt());
        return dto;
    }
    
    private Customer convertToEntity(CustomerDTO dto) {
        Customer customer = new Customer();
        customer.setFirstName(dto.getFirstName());
        customer.setLastName(dto.getLastName());
        customer.setEmail(dto.getEmail());
        customer.setPhone(dto.getPhone());
        customer.setLicenseNumber(dto.getLicenseNumber());
        return customer;
    }
}