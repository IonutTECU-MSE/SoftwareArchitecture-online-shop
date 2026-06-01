package com.onlineshop.cartservice.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.onlineshop.cartservice.dto.AddCartItemRequest;
import com.onlineshop.cartservice.dto.CartItemResponse;
import com.onlineshop.cartservice.dto.CartResponse;
import com.onlineshop.cartservice.dto.ProductResponse;
import com.onlineshop.cartservice.dto.UpdateCartItemQuantityRequest;
import com.onlineshop.cartservice.dto.UserResponse;
import com.onlineshop.cartservice.model.Cart;
import com.onlineshop.cartservice.model.CartItem;
import com.onlineshop.cartservice.repository.CartRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CartService {

    private final CartRepository cartRepository;
    private final RestTemplate restTemplate;

    @Value("${auth.service.url}")
    private String authServiceUrl;

    @Value("${product.service.url}")
    private String productServiceUrl;

    public CartResponse addItemToCart(Long userId, AddCartItemRequest request) {
        UserResponse user = getUserFromAuthService(userId);
        ProductResponse product = getProductFromProductService(request.getProductId());

        if (product.getActive() == null || !product.getActive()) {
            throw new RuntimeException("Product is inactive");
        }

        Cart cart = cartRepository.findByUserId(userId)
                .orElseGet(() -> createEmptyCart(user));

        if (cart.getItems() == null) {
            cart.setItems(new ArrayList<>());
        }

        Optional<CartItem> existingItemOptional = cart.getItems()
                .stream()
                .filter(item -> item.getProductId().equals(product.getId()))
                .findFirst();

        int requestedTotalQuantity = request.getQuantity();

        if (existingItemOptional.isPresent()) {
            requestedTotalQuantity += existingItemOptional.get().getQuantity();
        }

        if (product.getStockQuantity() < requestedTotalQuantity) {
            throw new RuntimeException("Not enough stock for product: " + product.getName());
        }

        if (existingItemOptional.isPresent()) {
            CartItem existingItem = existingItemOptional.get();
            existingItem.setQuantity(requestedTotalQuantity);
            existingItem.setLineTotal(product.getPrice().multiply(BigDecimal.valueOf(requestedTotalQuantity)));
        } else {
            CartItem newItem = CartItem.builder()
                    .productId(product.getId())
                    .productName(product.getName())
                    .unitPrice(product.getPrice())
                    .quantity(request.getQuantity())
                    .lineTotal(product.getPrice().multiply(BigDecimal.valueOf(request.getQuantity())))
                    .cart(cart)
                    .build();

            cart.getItems().add(newItem);
        }

        recalculateCart(cart, user.getDiscountPercent());

        Cart savedCart = cartRepository.save(cart);

        return mapToResponse(savedCart);
    }

    public CartResponse getCartByUserId(Long userId) {
        UserResponse user = getUserFromAuthService(userId);

        Cart cart = cartRepository.findByUserId(userId)
                .orElseGet(() -> cartRepository.save(createEmptyCart(user)));

        recalculateCart(cart, user.getDiscountPercent());

        Cart savedCart = cartRepository.save(cart);

        return mapToResponse(savedCart);
    }

    public CartResponse removeProductFromCart(Long userId, Long productId) {
        UserResponse user = getUserFromAuthService(userId);

        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Cart not found for user id: " + userId));

        if (cart.getItems() != null) {
            cart.getItems().removeIf(item -> item.getProductId().equals(productId));
        }

        recalculateCart(cart, user.getDiscountPercent());

        Cart savedCart = cartRepository.save(cart);

        return mapToResponse(savedCart);
    }

    public CartResponse clearCart(Long userId) {
        UserResponse user = getUserFromAuthService(userId);

        Cart cart = cartRepository.findByUserId(userId)
                .orElseGet(() -> createEmptyCart(user));

        if (cart.getItems() != null) {
            cart.getItems().clear();
        }

        recalculateCart(cart, user.getDiscountPercent());

        Cart savedCart = cartRepository.save(cart);

        return mapToResponse(savedCart);
    }

    private Cart createEmptyCart(UserResponse user) {
        return Cart.builder()
                .userId(user.getId())
                .subtotal(BigDecimal.ZERO)
                .discountPercent(user.getDiscountPercent())
                .discountAmount(BigDecimal.ZERO)
                .total(BigDecimal.ZERO)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .items(new ArrayList<>())
                .build();
    }

    private void recalculateCart(Cart cart, Integer discountPercent) {
        BigDecimal subtotal = BigDecimal.ZERO;

        if (cart.getItems() != null) {
            subtotal = cart.getItems()
                    .stream()
                    .map(CartItem::getLineTotal)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
        }

        BigDecimal discountAmount = subtotal
                .multiply(BigDecimal.valueOf(discountPercent))
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);

        BigDecimal total = subtotal.subtract(discountAmount);

        cart.setSubtotal(subtotal);
        cart.setDiscountPercent(discountPercent);
        cart.setDiscountAmount(discountAmount);
        cart.setTotal(total);
        cart.setUpdatedAt(LocalDateTime.now());
    }

    private UserResponse getUserFromAuthService(Long userId) {
        String url = authServiceUrl + "/api/auth/users/" + userId;

        UserResponse user = restTemplate.getForObject(url, UserResponse.class);

        if (user == null) {
            throw new RuntimeException("User not found with id: " + userId);
        }

        return user;
    }

    private ProductResponse getProductFromProductService(Long productId) {
        String url = productServiceUrl + "/api/products/" + productId;

        ProductResponse product = restTemplate.getForObject(url, ProductResponse.class);

        if (product == null) {
            throw new RuntimeException("Product not found with id: " + productId);
        }

        return product;
    }

    private CartResponse mapToResponse(Cart cart) {
        List<CartItemResponse> itemResponses = new ArrayList<>();

        if (cart.getItems() != null) {
            itemResponses = cart.getItems()
                    .stream()
                    .map(item -> CartItemResponse.builder()
                            .productId(item.getProductId())
                            .productName(item.getProductName())
                            .unitPrice(item.getUnitPrice())
                            .quantity(item.getQuantity())
                            .lineTotal(item.getLineTotal())
                            .build())
                    .toList();
        }

        return CartResponse.builder()
                .cartId(cart.getId())
                .userId(cart.getUserId())
                .discountPercent(cart.getDiscountPercent())
                .subtotal(cart.getSubtotal())
                .discountAmount(cart.getDiscountAmount())
                .total(cart.getTotal())
                .items(itemResponses)
                .build();
    }

    public CartResponse updateItemQuantity(Long userId, Long productId, UpdateCartItemQuantityRequest request) {
    UserResponse user = getUserFromAuthService(userId);

    Cart cart = cartRepository.findByUserId(userId)
            .orElseThrow(() -> new RuntimeException("Cart not found for user id: " + userId));

    if (cart.getItems() == null || cart.getItems().isEmpty()) {
        throw new RuntimeException("Cart is empty");
    }

    if (request.getQuantity() == 0) {
        cart.getItems().removeIf(item -> item.getProductId().equals(productId));

        recalculateCart(cart, user.getDiscountPercent());

        Cart savedCart = cartRepository.save(cart);

        return mapToResponse(savedCart);
    }

    ProductResponse product = getProductFromProductService(productId);

    if (product.getActive() == null || !product.getActive()) {
        throw new RuntimeException("Product is inactive");
    }

    if (product.getStockQuantity() < request.getQuantity()) {
        throw new RuntimeException("Not enough stock for product: " + product.getName());
    }

    CartItem itemToUpdate = cart.getItems()
            .stream()
            .filter(item -> item.getProductId().equals(productId))
            .findFirst()
            .orElseThrow(() -> new RuntimeException("Product not found in cart"));

    itemToUpdate.setQuantity(request.getQuantity());
    itemToUpdate.setProductName(product.getName());
    itemToUpdate.setUnitPrice(product.getPrice());
    itemToUpdate.setLineTotal(product.getPrice().multiply(java.math.BigDecimal.valueOf(request.getQuantity())));

    recalculateCart(cart, user.getDiscountPercent());

    Cart savedCart = cartRepository.save(cart);

    return mapToResponse(savedCart);
}
}
