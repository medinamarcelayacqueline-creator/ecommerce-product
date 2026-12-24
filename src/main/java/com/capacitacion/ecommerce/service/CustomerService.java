package com.capacitacion.ecommerce.service;

import com.capacitacion.ecommerce.dto.CustomerRequestDto;
import com.capacitacion.ecommerce.model.Customer;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class CustomerService {

    private final List<Customer> customers = new ArrayList<>();
    private Long nextId = 1L;

    public Customer create(CustomerRequestDto dto) {
        Customer c = new Customer();
        c.setId(nextId++);
        c.setFirstName(dto.getFirstName());
        c.setLastName(dto.getLastName());
        c.setEmail(dto.getEmail());
        c.setPhone(dto.getPhone());

        customers.add(c);
        return c;
    }

    public Customer findById(Long id) {
        return customers.stream()
                .filter(c -> c.getId().equals(id))
                .findFirst()
                .orElse(null);
    }
}
