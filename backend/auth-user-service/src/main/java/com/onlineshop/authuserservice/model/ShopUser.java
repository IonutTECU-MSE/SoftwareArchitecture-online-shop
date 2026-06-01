package com.onlineshop.authuserservice.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name= "shop_user")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder

public class ShopUser {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String fullName;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false)
    private String role;

    @Column(nullable = false)
    private Integer discountPercent;

}
