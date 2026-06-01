package com.onlineshop.shopfacadeservice.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateCartItemQuantityRequest {
    private Integer quantity;
}