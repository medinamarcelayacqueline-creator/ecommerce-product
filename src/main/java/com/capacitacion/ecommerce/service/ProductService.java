package com.capacitacion.ecommerce.service;

import com.capacitacion.ecommerce.dto.ProductRequestDto;
import com.capacitacion.ecommerce.dto.ProductResponseDto;
import com.capacitacion.ecommerce.model.Product;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class ProductService {

    private final List<Product> products = new ArrayList<>();
    private Long nextId = 1L;

    public List<ProductResponseDto> findAll() {
        return products.stream()
                .map(this::toResponseDto)
                .toList();
    }

    public ProductResponseDto findById(Long id) {
        return products.stream()
                .filter(p -> p.getId().equals(id))
                .findFirst()
                .map(this::toResponseDto)
                .orElse(null);
    }

    public ProductResponseDto create(ProductRequestDto dto) {
        Product product = new Product();
        product.setId(nextId++);
        product.setName(dto.getName());
        product.setDescription(dto.getDescription());
        product.setPrice(dto.getPrice());
        product.setStock(dto.getStock());

        products.add(product);

        return toResponseDto(product);
    }

    public ProductResponseDto addStock(Long id, Integer quantity) {
        Product product = products.stream()
                .filter(p -> p.getId().equals(id))
                .findFirst()
                .orElse(null);

        if (product == null) {
            return null;
        }

        if (quantity <= 0) {
            return null;
        }

        product.setStock(product.getStock() + quantity);

        return toResponseDto(product);
    }

    private ProductResponseDto toResponseDto(Product product) {
        ProductResponseDto dto = new ProductResponseDto();
        dto.setId(product.getId());
        dto.setName(product.getName());
        dto.setDescription(product.getDescription());
        dto.setPrice(product.getPrice());
        dto.setStock(product.getStock());
        return dto;
    }
}
