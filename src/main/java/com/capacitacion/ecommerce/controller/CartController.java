package com.capacitacion.ecommerce.controller;

import com.capacitacion.ecommerce.dto.AddCartItemRequestDto;
import com.capacitacion.ecommerce.dto.CartResponseDto;
import com.capacitacion.ecommerce.service.CartService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/carts")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @PostMapping
    public ResponseEntity<CartResponseDto> createCart() {
        CartResponseDto created = cartService.createCart();
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CartResponseDto> getById(@PathVariable Long id) {
        return ResponseEntity.ok(cartService.findById(id));
    }

    @PostMapping("/{cartId}/items")
    public ResponseEntity<CartResponseDto> addItem(
            @PathVariable Long cartId,
            @Valid @RequestBody AddCartItemRequestDto request) {
        CartResponseDto updated = cartService.addItem(cartId, request);
        return ResponseEntity.ok(updated);
    }
}