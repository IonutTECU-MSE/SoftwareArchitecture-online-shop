package com.onlineshop.cartservice.controller;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.onlineshop.cartservice.dto.AddCartItemRequest;
import com.onlineshop.cartservice.dto.CartResponse;
import com.onlineshop.cartservice.dto.UpdateCartItemQuantityRequest;
import com.onlineshop.cartservice.service.CartService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/carts")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class CartController {

    private final CartService cartService;

    @PostMapping("/{userId}/items")
    public CartResponse addItemToCart(
            @PathVariable Long userId,
            @Valid @RequestBody AddCartItemRequest request
    ) {
        return cartService.addItemToCart(userId, request);
    }

    @GetMapping("/{userId}")
    public CartResponse getCartByUserId(@PathVariable Long userId) {
        return cartService.getCartByUserId(userId);
    }

    @DeleteMapping("/{userId}/items/{productId}")
    public CartResponse removeProductFromCart(
            @PathVariable Long userId,
            @PathVariable Long productId
    ) {
        return cartService.removeProductFromCart(userId, productId);
    }
    

    @DeleteMapping("/{userId}/clear")
    public CartResponse clearCart(@PathVariable Long userId) {
        return cartService.clearCart(userId);
    }

    @PutMapping("/{userId}/items/{productId}/quantity")
public CartResponse updateItemQuantity(
        @PathVariable Long userId,
        @PathVariable Long productId,
        @Valid @RequestBody UpdateCartItemQuantityRequest request
) {
    return cartService.updateItemQuantity(userId, productId, request);
}
}