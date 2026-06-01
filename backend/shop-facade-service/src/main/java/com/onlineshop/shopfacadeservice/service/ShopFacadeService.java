package com.onlineshop.shopfacadeservice.service;

import com.onlineshop.shopfacadeservice.dto.*;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.HttpEntity;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ShopFacadeService {

    private final RestTemplate restTemplate;

    @Value("${auth.service.url}")
    private String authServiceUrl;

    @Value("${product.service.url}")
    private String productServiceUrl;

    @Value("${cart.service.url}")
    private String cartServiceUrl;

    @Value("${payment.service.url}")
    private String paymentServiceUrl;

    @Value("${invoice.service.url}")
    private String invoiceServiceUrl;

    public UserResponse register(RegisterRequest request) {
        return restTemplate.postForObject(
                authServiceUrl + "/api/auth/register",
                request,
                UserResponse.class
        );
    }

    public UserResponse login(LoginRequest request) {
        return restTemplate.postForObject(
                authServiceUrl + "/api/auth/login",
                request,
                UserResponse.class
        );
    }

    public List<ProductResponse> getProducts() {
        ResponseEntity<List<ProductResponse>> response = restTemplate.exchange(
                productServiceUrl + "/api/products",
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<ProductResponse>>() {
                }
        );

        return response.getBody();
    }

    public CartResponse addItemToCart(Long userId, AddCartItemRequest request) {
        return restTemplate.postForObject(
                cartServiceUrl + "/api/carts/" + userId + "/items",
                request,
                CartResponse.class
        );
    }

    public CartResponse getCart(Long userId) {
        return restTemplate.getForObject(
                cartServiceUrl + "/api/carts/" + userId,
                CartResponse.class
        );
    }

    public CartResponse removeItemFromCart(Long userId, Long productId) {
        ResponseEntity<CartResponse> response = restTemplate.exchange(
                cartServiceUrl + "/api/carts/" + userId + "/items/" + productId,
                HttpMethod.DELETE,
                null,
                CartResponse.class
        );

        return response.getBody();
    }

    public CartResponse clearCart(Long userId) {
        ResponseEntity<CartResponse> response = restTemplate.exchange(
                cartServiceUrl + "/api/carts/" + userId + "/clear",
                HttpMethod.DELETE,
                null,
                CartResponse.class
        );

        return response.getBody();
    }

    public CheckoutResponse checkout(CheckoutRequest request) {
        CartResponse cart = getCart(request.getUserId());

        if (cart == null || cart.getCartId() == null) {
            throw new RuntimeException("Cart not found for user id: " + request.getUserId());
        }

        if (cart.getItems() == null || cart.getItems().isEmpty()) {
            throw new RuntimeException("Cart is empty");
        }

        PaymentRequest paymentRequest = new PaymentRequest();
        paymentRequest.setCartId(cart.getCartId());
        paymentRequest.setUserId(cart.getUserId());
        paymentRequest.setAmount(cart.getTotal());
        paymentRequest.setPaymentMethod(request.getPaymentMethod());
        paymentRequest.setCardNumber(request.getCardNumber());
        paymentRequest.setCardHolder(request.getCardHolder());
        paymentRequest.setInstallments(request.getInstallments());

        PaymentResponse payment = restTemplate.postForObject(
                paymentServiceUrl + "/api/payments",
                paymentRequest,
                PaymentResponse.class
        );

        if (payment == null || payment.getPaymentId() == null) {
            throw new RuntimeException("Payment failed");
        }

        if ("DECLINED".equalsIgnoreCase(payment.getStatus())) {
            throw new RuntimeException("Payment was declined. Invoice will not be generated.");
        }

        for (CartItemResponse item : cart.getItems()) {
            DecreaseStockRequest decreaseStockRequest = new DecreaseStockRequest();
            decreaseStockRequest.setQuantity(item.getQuantity());

            restTemplate.put(
                    productServiceUrl + "/api/products/" + item.getProductId() + "/stock/decrease",
                    decreaseStockRequest
            );
        }

        InvoiceRequest invoiceRequest = new InvoiceRequest();
        invoiceRequest.setUserId(cart.getUserId());
        invoiceRequest.setCartId(cart.getCartId());
        invoiceRequest.setPaymentId(payment.getPaymentId());
        invoiceRequest.setPaymentMethod(String.valueOf(payment.getPaymentMethod()));
        invoiceRequest.setPaymentStatus(String.valueOf(payment.getStatus()));
        invoiceRequest.setSubtotal(cart.getSubtotal());
        invoiceRequest.setDiscountAmount(cart.getDiscountAmount());
        invoiceRequest.setTotalAmount(cart.getTotal());

        InvoiceResponse invoice = restTemplate.postForObject(
                invoiceServiceUrl + "/api/invoices",
                invoiceRequest,
                InvoiceResponse.class
        );

        return CheckoutResponse.builder()
                .cart(cart)
                .payment(payment)
                .invoice(invoice)
                .build();
    }

    public CartResponse updateItemQuantity(Long userId, Long productId, UpdateCartItemQuantityRequest request) {
    HttpEntity<UpdateCartItemQuantityRequest> entity = new HttpEntity<>(request);

    ResponseEntity<CartResponse> response = restTemplate.exchange(
            cartServiceUrl + "/api/carts/" + userId + "/items/" + productId + "/quantity",
            HttpMethod.PUT,
            entity,
            CartResponse.class
    );

    return response.getBody();
}
}