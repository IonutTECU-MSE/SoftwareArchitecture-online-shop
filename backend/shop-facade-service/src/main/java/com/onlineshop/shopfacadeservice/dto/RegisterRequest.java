package com.onlineshop.shopfacadeservice.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RegisterRequest {
    private String fullName;
    private String email;
    private String password;
    private String role;
    private Integer discountPercent;
}