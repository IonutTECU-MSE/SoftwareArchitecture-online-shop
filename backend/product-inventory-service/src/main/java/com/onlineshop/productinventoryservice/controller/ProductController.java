package com.onlineshop.productinventoryservice.controller;

import com.onlineshop.productinventoryservice.dto.DecreaseStockRequest;
import com.onlineshop.productinventoryservice.dto.ProductRequest;
import com.onlineshop.productinventoryservice.dto.ProductResponse;
import com.onlineshop.productinventoryservice.dto.StockResponse;
import com.onlineshop.productinventoryservice.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class ProductController {

    private final ProductService productService;

    @PostMapping
    public ProductResponse createProduct(@Valid @RequestBody ProductRequest request) {
        return productService.createProduct(request);
    }

    @GetMapping
    public List<ProductResponse> getAllProducts() {
        return productService.getAllProducts();
    }

    @GetMapping("/{id}")
    public ProductResponse getProductById(@PathVariable Long id) {
        return productService.getProductById(id);
    }

    @PutMapping("/{id}")
    public ProductResponse updateProduct(
            @PathVariable Long id,
            @Valid @RequestBody ProductRequest request
    ) {
        return productService.updateProduct(id, request);
    }

    @DeleteMapping("/{id}")
    public void deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
    }

    @GetMapping("/{id}/stock")
    public StockResponse getStock(@PathVariable Long id) {
        return productService.getStock(id);
    }

    @PutMapping("/{id}/stock/decrease")
    public ProductResponse decreaseStock(
            @PathVariable Long id,
            @Valid @RequestBody DecreaseStockRequest request
    ) {
        return productService.decreaseStock(id, request);
    }
}