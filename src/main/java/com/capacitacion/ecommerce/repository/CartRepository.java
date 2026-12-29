package com.capacitacion.ecommerce.repository;

import com.capacitacion.ecommerce.model.Cart;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CartRepository extends JpaRepository<Cart, Long> {
}