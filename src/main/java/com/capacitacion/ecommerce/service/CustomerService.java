package com.capacitacion.ecommerce.service;

import com.capacitacion.ecommerce.dto.CustomerRequestDto;
import com.capacitacion.ecommerce.dto.CustomerResponseDto;
import com.capacitacion.ecommerce.exception.ResourceNotFoundException;
import com.capacitacion.ecommerce.model.Customer;
import com.capacitacion.ecommerce.repository.CustomerRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    public List<CustomerResponseDto> findAll() {
        return customerRepository.findAll().stream()
                .map(this::toResponseDto)
                .toList();
    }

    public CustomerResponseDto findById(Long id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente no encontrado con id: " + id));
        return toResponseDto(customer);
    }

    public CustomerResponseDto create(CustomerRequestDto dto) {
        Customer customer = new Customer();
        customer.setFirstName(dto.getFirstName().trim());
        customer.setLastName(dto.getLastName().trim());
        customer.setEmail(dto.getEmail().trim());
        customer.setPhone((dto.getPhone() == null || dto.getPhone().isBlank()) ? null : dto.getPhone().trim());

        Customer saved = customerRepository.save(customer);
        return toResponseDto(saved);
    }

    private CustomerResponseDto toResponseDto(Customer customer) {
        CustomerResponseDto dto = new CustomerResponseDto();
        dto.setId(customer.getId());
        dto.setFirstName(customer.getFirstName());
        dto.setLastName(customer.getLastName());
        dto.setEmail(customer.getEmail());
        dto.setPhone(customer.getPhone());
        return dto;
    }
}