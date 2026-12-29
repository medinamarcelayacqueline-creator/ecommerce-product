package com.capacitacion.ecommerce.service;

import com.capacitacion.ecommerce.dto.ProductRequestDto;
import com.capacitacion.ecommerce.dto.ProductResponseDto;
import com.capacitacion.ecommerce.exception.ConflictException;
import com.capacitacion.ecommerce.exception.ResourceNotFoundException;
import com.capacitacion.ecommerce.model.Product;
import com.capacitacion.ecommerce.repository.ProductRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public Page<ProductResponseDto> findAll(
            String category,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            Pageable pageable) {
        String normalizedCategory = (category == null || category.isBlank()) ? null : category.trim();
        return productRepository
                .searchProducts(normalizedCategory, minPrice, maxPrice, pageable)
                .map(this::toResponseDto);
    }

    public ProductResponseDto findById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado con id: " + id));
        return toResponseDto(product);
    }

    public List<ProductResponseDto> searchByName(String name) {
        return productRepository.findByNameContainingIgnoreCase(name).stream()
                .map(this::toResponseDto)
                .toList();
    }

    public List<ProductResponseDto> searchByNameQuery(String name) {
        return productRepository.searchByName(name).stream()
                .map(this::toResponseDto)
                .toList();
    }

    public List<ProductResponseDto> searchByPattern(String pattern) {
        return productRepository.findByNameLike(pattern).stream()
                .map(this::toResponseDto)
                .toList();
    }

    public List<ProductResponseDto> findByCategory(String category) {
        return productRepository.findByCategory(category).stream()
                .map(this::toResponseDto)
                .toList();
    }

    public List<ProductResponseDto> findByPriceRange(BigDecimal min, BigDecimal max) {
        return productRepository.findByPriceBetween(min, max).stream()
                .map(this::toResponseDto)
                .toList();
    }

    public List<ProductResponseDto> findTopByCategoryOrderByPriceDesc(String category) {
        return productRepository.findByCategoryOrderByPriceDesc(category).stream()
                .map(this::toResponseDto)
                .toList();
    }

    public Long countByCategory(String category) {
        return productRepository.countByCategory(category);
    }

    public ProductResponseDto create(ProductRequestDto dto) {
        if (productRepository.findByNameContainingIgnoreCase(dto.getName()).stream()
                .anyMatch(p -> p.getName().equalsIgnoreCase(dto.getName().trim()))) {
            throw new ConflictException("Ya existe un producto con el nombre: " + dto.getName().trim());
        }

        Product product = new Product();
        product.setName(dto.getName().trim());
        product.setDescription(dto.getDescription());
        product.setCategory(dto.getCategory().trim());
        product.setPrice(dto.getPrice());
        product.setStock(dto.getStock());

        Product saved = productRepository.save(product);
        return toResponseDto(saved);
    }

    public ProductResponseDto addStock(Long id, Integer quantity) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado con id: " + id));

        if (quantity == null || quantity <= 0) {
            throw new ConflictException("La cantidad a agregar debe ser mayor a cero");
        }

        product.setStock(product.getStock() + quantity);
        Product saved = productRepository.save(product);
        return toResponseDto(saved);
    }

    private ProductResponseDto toResponseDto(Product product) {
        ProductResponseDto dto = new ProductResponseDto();
        dto.setId(product.getId());
        dto.setName(product.getName());
        dto.setDescription(product.getDescription());
        dto.setCategory(product.getCategory());
        dto.setPrice(product.getPrice());
        dto.setStock(product.getStock());
        return dto;
    }
}