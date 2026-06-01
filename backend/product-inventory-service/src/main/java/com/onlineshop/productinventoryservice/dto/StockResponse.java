package com.onlineshop.productinventoryservice.dto;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class StockResponse {

    private Long productId;
    private String productName;
    private Integer stockQuantity;
    private Boolean inStock;

}
