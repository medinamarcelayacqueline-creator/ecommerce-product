package com.capacitacion.ecommerce.service;

import com.capacitacion.ecommerce.dto.AddCartItemRequestDto;
import com.capacitacion.ecommerce.dto.CartItemResponseDto;
import com.capacitacion.ecommerce.dto.CartResponseDto;
import com.capacitacion.ecommerce.exception.ConflictException;
import com.capacitacion.ecommerce.exception.ResourceNotFoundException;
import com.capacitacion.ecommerce.model.Cart;
import com.capacitacion.ecommerce.model.CartItem;
import com.capacitacion.ecommerce.model.Product;
import com.capacitacion.ecommerce.repository.CartRepository;
import com.capacitacion.ecommerce.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CartService {

    private final CartRepository cartRepository;
    private final ProductRepository productRepository;

    public CartService(CartRepository cartRepository, ProductRepository productRepository) {
        this.cartRepository = cartRepository;
        this.productRepository = productRepository;
    }

    public CartResponseDto createCart() {
        Cart saved = cartRepository.save(new Cart());
        return toCartResponseDto(saved);
    }

    public CartResponseDto findById(Long id) {
        Cart cart = cartRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Carrito no encontrado con id: " + id));
        return toCartResponseDto(cart);
    }

    @Transactional
    public CartResponseDto addItem(Long cartId, AddCartItemRequestDto request) {
        if (request.getQuantity() == null || request.getQuantity() <= 0) {
            throw new ConflictException("La cantidad debe ser mayor a cero");
        }

        Cart cart = cartRepository.findById(cartId)
                .orElseThrow(() -> new ResourceNotFoundException("Carrito no encontrado con id: " + cartId));

        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado con id: " + request.getProductId()));

        if (product.getStock() == null || product.getStock() < request.getQuantity()) {
            throw new ConflictException("Stock insuficiente para el producto: " + product.getName());
        }

        CartItem item = new CartItem();
        item.setProduct(product);
        item.setQuantity(request.getQuantity());

        cart.addItem(item);

        Cart savedCart = cartRepository.save(cart);
        return toCartResponseDto(savedCart);
    }

    private CartResponseDto toCartResponseDto(Cart cart) {
        CartResponseDto dto = new CartResponseDto();
        dto.setId(cart.getId());
        List<CartItemResponseDto> items = cart.getItems().stream()
                .map(i -> new CartItemResponseDto(
                        i.getProduct().getId(),
                        i.getProduct().getName(),
                        i.getProduct().getPrice(),
                        i.getQuantity()
                ))
                .toList();
        dto.setItems(items);
        return dto;
    }
}