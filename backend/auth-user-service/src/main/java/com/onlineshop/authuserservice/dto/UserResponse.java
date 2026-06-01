package com.onlineshop.authuserservice.dto;

import lombok.Builder;
import lombok.Getter;

@Builder
@Getter

public class UserResponse {
    private Long id;
    private String fullName;
    private String email;
    private String role;
    private Integer discountPercent;

}
