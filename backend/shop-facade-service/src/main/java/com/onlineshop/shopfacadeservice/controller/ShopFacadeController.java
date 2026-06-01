package com.onlineshop.shopfacadeservice.controller;

import java.util.List;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.onlineshop.shopfacadeservice.dto.AddCartItemRequest;
import com.onlineshop.shopfacadeservice.dto.CartResponse;
import com.onlineshop.shopfacadeservice.dto.CheckoutRequest;
import com.onlineshop.shopfacadeservice.dto.CheckoutResponse;
import com.onlineshop.shopfacadeservice.dto.LoginRequest;
import com.onlineshop.shopfacadeservice.dto.ProductResponse;
import com.onlineshop.shopfacadeservice.dto.RegisterRequest;
import com.onlineshop.shopfacadeservice.dto.UpdateCartItemQuantityRequest;
import com.onlineshop.shopfacadeservice.dto.UserResponse;
import com.onlineshop.shopfacadeservice.service.ShopFacadeService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/shop")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class ShopFacadeController {

    private final ShopFacadeService shopFacadeService;

    @PostMapping("/register")
    public UserResponse register(@RequestBody RegisterRequest request) {
        return shopFacadeService.register(request);
    }

    @PostMapping("/login")
    public UserResponse login(@RequestBody LoginRequest request) {
        return shopFacadeService.login(request);
    }

    @GetMapping("/products")
    public List<ProductResponse> getProducts() {
        return shopFacadeService.getProducts();
    }

    @PostMapping("/cart/{userId}/items")
    public CartResponse addItemToCart(
            @PathVariable Long userId,
            @RequestBody AddCartItemRequest request
    ) {
        return shopFacadeService.addItemToCart(userId, request);
    }

    @GetMapping("/cart/{userId}")
    public CartResponse getCart(@PathVariable Long userId) {
        return shopFacadeService.getCart(userId);
    }

    @PostMapping("/checkout")
    public CheckoutResponse checkout(@RequestBody CheckoutRequest request) {
        return shopFacadeService.checkout(request);
    }
    @DeleteMapping("/cart/{userId}/items/{productId}")
    public CartResponse removeItemFromCart(
            @PathVariable Long userId,
            @PathVariable Long productId
    ) {
        return shopFacadeService.removeItemFromCart(userId, productId);
    }

    @DeleteMapping("/cart/{userId}/clear")
    public CartResponse clearCart(@PathVariable Long userId) {
        return shopFacadeService.clearCart(userId);
    }

    @PutMapping("/cart/{userId}/items/{productId}/quantity")
public CartResponse updateItemQuantity(
        @PathVariable Long userId,
        @PathVariable Long productId,
        @RequestBody UpdateCartItemQuantityRequest request
) {
    return shopFacadeService.updateItemQuantity(userId, productId, request);
}
}