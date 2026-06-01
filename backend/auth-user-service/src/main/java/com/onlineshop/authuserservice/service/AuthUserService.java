package com.onlineshop.authuserservice.service;

import com.onlineshop.authuserservice.dto.LoginRequest;
import com.onlineshop.authuserservice.dto.RegisterRequest;
import com.onlineshop.authuserservice.dto.UserResponse;
import com.onlineshop.authuserservice.model.ShopUser;
import com.onlineshop.authuserservice.repository.ShopUserRepository;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AuthUserService {
    private final ShopUserRepository shopUserRepository;

    public UserResponse register(RegisterRequest request) {
        String email = request.getEmail().trim().toLowerCase();

        if (shopUserRepository.existsByEmailIgnoreCase(email)) {
            throw new RuntimeException("Email already exists");
        }

        ShopUser user = ShopUser.builder()
                .fullName(request.getFullName())
                .email(email)
                .password(request.getPassword())
                .role(request.getRole().toUpperCase())
                .discountPercent(request.getDiscountPercent())
                .build();

        ShopUser savedUser = shopUserRepository.save(user);

        return mapToResponse(savedUser);
    }

    public UserResponse login(LoginRequest request) {
        String email = request.getEmail().trim();

        ShopUser user = shopUserRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new RuntimeException("Invalid email or password"));

        if (!user.getPassword().equals(request.getPassword())) {
            throw new RuntimeException("Invalid email or password");
        }

        return mapToResponse(user);
    }
    public List<UserResponse> getAllUsers(){
        return shopUserRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    private UserResponse mapToResponse(ShopUser user){
        return UserResponse.builder()
                .id(user.getId())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .role(user.getRole())
                .discountPercent(user.getDiscountPercent())
                .build();
    }
    public UserResponse getUserById(Long id) {
        ShopUser user = shopUserRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));

        return mapToResponse(user);
    }
}