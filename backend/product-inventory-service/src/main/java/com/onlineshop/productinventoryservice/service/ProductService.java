package com.onlineshop.productinventoryservice.service;

import com.onlineshop.productinventoryservice.dto.DecreaseStockRequest;
import com.onlineshop.productinventoryservice.dto.ProductRequest;
import com.onlineshop.productinventoryservice.dto.ProductResponse;
import com.onlineshop.productinventoryservice.dto.StockResponse;
import com.onlineshop.productinventoryservice.model.Product;
import com.onlineshop.productinventoryservice.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;

    public ProductResponse createProduct(ProductRequest request) {
        Product product = Product.builder()
                .name(request.getName())
                .description(request.getDescription())
                .category(request.getCategory())
                .price(request.getPrice())
                .stockQuantity(request.getStockQuantity())
                .active(true)
                .build();

        Product savedProduct = productRepository.save(product);

        return mapToResponse(savedProduct);
    }

    public List<ProductResponse> getAllProducts() {
        return productRepository.findByActiveTrue()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public ProductResponse getProductById(Long id) {
        Product product = getProductEntityById(id);
        return mapToResponse(product);
    }

    public ProductResponse updateProduct(Long id, ProductRequest request) {
        Product product = getProductEntityById(id);

        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setCategory(request.getCategory());
        product.setPrice(request.getPrice());
        product.setStockQuantity(request.getStockQuantity());

        Product updatedProduct = productRepository.save(product);

        return mapToResponse(updatedProduct);
    }

    public void deleteProduct(Long id) {
        Product product = getProductEntityById(id);
        product.setActive(false);
        productRepository.save(product);
    }

    public StockResponse getStock(Long id) {
        Product product = getProductEntityById(id);

        return StockResponse.builder()
                .productId(product.getId())
                .productName(product.getName())
                .stockQuantity(product.getStockQuantity())
                .inStock(product.getStockQuantity() > 0)
                .build();
    }

    public ProductResponse decreaseStock(Long id, DecreaseStockRequest request) {
        Product product = getProductEntityById(id);

        if (!product.getActive()) {
            throw new RuntimeException("Product is inactive");
        }

        if (product.getStockQuantity() < request.getQuantity()) {
            throw new RuntimeException("Not enough stock for product: " + product.getName());
        }

        product.setStockQuantity(product.getStockQuantity() - request.getQuantity());

        Product updatedProduct = productRepository.save(product);

        return mapToResponse(updatedProduct);
    }

    private Product getProductEntityById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found with id: " + id));
    }

    private ProductResponse mapToResponse(Product product) {
        return ProductResponse.builder()
                .id(product.getId())
                .name(product.getName())
                .description(product.getDescription())
                .category(product.getCategory())
                .price(product.getPrice())
                .stockQuantity(product.getStockQuantity())
                .active(product.getActive())
                .inStock(product.getStockQuantity() > 0)
                .build();
    }
}